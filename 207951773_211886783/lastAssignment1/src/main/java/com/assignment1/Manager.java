package com.assignment1;
import com.google.gson.Gson;
import software.amazon.awssdk.services.sqs.model.Message;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.*;

public class Manager {

    final static AWS aws = AWS.InstanceHolder.getInstance(false);
    static boolean terminate = false;
    static int NMassges;


    public static final int MaxWorkers = 8;
    public static int currentReviews = 0;
    public static int currWorkersNumber = 0;
    public static Object currentReviewsLock = new Object();

    public static void main(String[] args){
        if(!aws.existQ(aws.manager2Workers))
            aws.createSqsQueue(aws.manager2Workers);
        ExecutorService pool = Executors.newFixedThreadPool(4);
        ArrayList<CompletableFuture<Void>> futureList = new ArrayList<CompletableFuture<Void>>();
        while(!terminate){
            List<Message> messagesList = aws.receiveMessages(aws.local2Manager, 1); // get message
            if(messagesList != null && messagesList.size() > 0) {
                CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                    String worker2Manager = aws.workers2Manager + System.currentTimeMillis();
                    aws.createSqsQueue(worker2Manager);
                    TheSQSMassages message = new Gson().fromJson(messagesList.get(0).body(), TheSQSMassages.class);
                    NMassges = message.NMassges;
                    Set<String> set = new HashSet<>();
                    int reviewSent = getReviews(message,set,worker2Manager);
                    terminate = message.terminate;
                    String str = getOutPut(reviewSent,set,worker2Manager);
                    aws.putObject(str, "output", message.bucket);
                    aws.sendMessage(message.queueUrl, "Finished");
                    aws.deleteQueue(worker2Manager);
                }, pool);
                futureList.add(future);
            }else{
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
        for(CompletableFuture<Void> future : futureList){
            try{
                future.get();
            }  catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
            }
        }
        aws.stopTheEC2Instances(aws.worker);
        aws.deleteQueue(aws.local2Manager);
        aws.deleteQueue(aws.manager2Workers);
        aws.deletethebucket(aws.jarbucket);
        aws.stopTheEC2Instances(aws.manager);
    }
    private static String getOutPut(int reviewSent, Set<String> set, String worker2Manager){
        int processedReviews = 0;
        StringBuilder strRes = new StringBuilder();
        while (processedReviews < reviewSent || !set.isEmpty()){
            List<Message> messages = aws.receiveMessages(worker2Manager, 1); 
            if (messages != null && messages.size() > 0) {
                TheSentiment result = new Gson().fromJson(messages.get(0).body(), TheSentiment.class);
                aws.deleteMessage(messages.get(0), worker2Manager);
                strRes.append(result.toString());
                strRes.append("\n");
                processedReviews++;
                set.remove(result.reviewId);
            }else{
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
        return strRes.toString();
    }

    private static int getReviews(TheSQSMassages message ,Set<String> set, String worker2Manager){
        int reviewSend = 0;
        int size = message.numberInputs;
        for (int i = 0; i < size; i++) {
            reviewSend += getMessageAndSendToWorker("input" + i, message.bucket, worker2Manager, set); // can create new workers if needed
        }
        return reviewSend;
    }
    private static int getMessageAndSendToWorker(String input, String bucket, String queue, Set<String> set){
        List<ItemReview> listInputs = aws.getObject(input, bucket); 
        int currentReviewsCounter = 0;
        int place = 0;
        for (ItemReview item : listInputs) {
            currentReviewsCounter += item.reviews.length;
            synchronized (currentReviewsLock) {
                currentReviews += item.reviews.length;
            }
            for (Review review : item.reviews) {
                WorkerReview toSend = new WorkerReview(review.id, bucket, input, place, queue);
                set.add(review.id);
                aws.sendMessage(aws.manager2Workers, toSend.toString()); 
            }
            synchronized (currentReviewsLock) {
                int workeresNeeds = currentReviews / NMassges;
                if (workeresNeeds > MaxWorkers) {
                    if ((MaxWorkers - currWorkersNumber) > 0) {
                        aws.createEc2Instance(aws.worker, aws.workerStart, (MaxWorkers - currWorkersNumber));
                        currWorkersNumber = MaxWorkers;
                    }
                } else if (workeresNeeds > currWorkersNumber) {
                    aws.createEc2Instance(aws.worker, aws.workerStart, workeresNeeds - currWorkersNumber);
                    currWorkersNumber = workeresNeeds;
                }
            }
            place++;
        }
        return currentReviewsCounter;
    }
}
