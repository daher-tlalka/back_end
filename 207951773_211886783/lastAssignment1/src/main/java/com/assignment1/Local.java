package com.assignment1;
import com.google.gson.Gson;
import software.amazon.awssdk.services.sqs.model.Message;
import java.util.concurrent.TimeUnit;

import java.io.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Local {
    static ArrayList<String> inputFilePath = new ArrayList<String>();
    static ArrayList<String> outputFilePath = new ArrayList<String>();
    final static AWS aws = AWS.InstanceHolder.getInstance(true);
    public static Boolean terminate;
    public static int NMassges = 0;
    public static String maven = "AWS-1.0-SNAPSHOT-jar-with-dependencies.jar";

    public static void main(String[] args) {

        String jarPath = Paths.get(System.getProperty("user.dir"))  + File.separator;

        //////////////Intering The Input///////////////////////////////////////
        interInput(args);

        ////////////////////////////////////////////////////////////////////////////////////////

        String bucket = aws.bucket + System.currentTimeMillis();

        aws.createBucketIfNotExists(aws.jarbucket);
        aws.putObject(Paths.get(jarPath + maven), "myJar", aws.jarbucket); 
        aws.createBucketIfNotExists(bucket);

        uploadFiles(bucket);

        aws.LookOutTheManager(); 

        if (!aws.existQ(aws.local2Manager))
            aws.createSqsQueue(aws.local2Manager);

        String manager2Local = "manager2LocalQueue" + System.currentTimeMillis();

        aws.createSqsQueue(manager2Local);



        String msg = new TheSQSMassages(manager2Local, bucket, inputFilePath.size(), NMassges, terminate).toString();

        aws.sendMessage(aws.local2Manager, msg);

        Map<Integer, String> ColorResult = addTheColoers();
        
        // check messages from manager
        while (true) {
            List<Message> messages = aws.receiveMessages(manager2Local, 1);
            if (messages != null && messages.size() > 0) {
                aws.deleteMessage(messages.get(0), manager2Local);
                System.out.println("message recieved!");
                WriteTheHtmlFile(bucket,ColorResult);
                break;
            }else{
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
        

        aws.deletethebucket(bucket);
        aws.deleteQueue(manager2Local);
    }


    private static void WriteTheHtmlFile(String bucket, Map<Integer, String> ColorResult){
        Map<String, TheSentiment> listIds = aws.getObject1("output", bucket);
        for (int i = 0 ; i < inputFilePath.size() ; i++) {
            List<ItemReview> items = readTheFile(inputFilePath.get(i));
             try {
                FileWriter fd = new FileWriter(new File(outputFilePath.get(i)));
                Writer writerToOutPut = new BufferedWriter(fd);
                StringBuilder res = new StringBuilder();
                res.append("<!DOCTYPE html>\n");
                res.append("<html>\n");
                res.append("<head>\n");
                res.append("<title>output"+i+"</title>\n");
                res.append("</head>\n<body>\n");
                res.append("<table border='1' width='90%'>");
                for (ItemReview item : items) {
                    res.append("<tr align='center'>\n<td colspan='6'><h3>"+item.title+"</h3></td>\n</tr>\n");
                    for (Review review : item.reviews) {
                        TheSentiment entity = listIds.get(review.id);
                        res.append("<tr align='center'>");
                        res.append("<td><a href='"+review.link+"' style='color:"+ColorResult.get(entity.sentiment)+"'>"+review.id+"</a></td>");
                        res.append("<td>"+review.title+"</td>");
                        int check = entity.sentiment + 1;
                        if(check != review.rating){
                            res.append("<td>Is Detected: Yes</td>");
                        }else{
                            res.append("<td>Is Detected: No</td>");
                        }
                        res.append("<td>"+entity.entity+"</td>");
                        res.append("</tr>\n");
                    }
                }
                res.append("</table>\n");
                res.append("</body>\n");
                res.append("</html>");
                writerToOutPut.write(res.toString());
                writerToOutPut.close();
            }catch(IOException e){
                 System.out.println(e.toString());
            }
        }
    
    }
    private static Map<Integer, String> addTheColoers() {
        Map<Integer,String> res = new HashMap<>();
        res.put(0, "#7C0101");
        res.put(1, "#FF0000");
        res.put(2, "#000000");
        res.put(3, "#81F881");
        res.put(4, "#015701");
        return res;
    }
    private static void uploadFiles(String bucket){
        for (int i = 0; i < inputFilePath.size(); i++) {
            File p = new File(inputFilePath.get(i));
            aws.putObject(p.toPath(), "input" + i, bucket);// uploading inputs to S3 bucket
        }
    }
    private static void interInput(String[] args){
        int size = args.length;
        if(size == 0){
            throw new RuntimeException();
        }
        else if(args[size - 1].equals("terminate")){
            terminate = true;
            NMassges = Integer.parseInt(args[size - 2]);
            size = (size - 2)/2;//to iterator to the inputsFIle and outputsFile
            
        }
        else{
            NMassges = Integer.parseInt(args[size - 1]);
            size = (size - 1)/2;//to iterator to the inputsFIle and outputsFile
            
        System.out.println("psps3 " + size);
        }
        for(int i = 0 ; i < size ; i++){
            inputFilePath.add(args[i]);
            outputFilePath.add(args[i + size]);
        }
    }

    public static List<ItemReview> readTheFile(String input){
        Gson gson = new Gson();
        try (Reader reader = new FileReader(input)) {
            BufferedReader buffer = new BufferedReader(reader);
            List<ItemReview> itemsResult = new ArrayList<>();
            String line;
            while ((line = buffer.readLine()) != null) {
                itemsResult.add(gson.fromJson(line,ItemReview.class));
            }
            return itemsResult;
        } catch (IOException e) {
        }
        return null;
    }
}
