package com.assignment1;
import com.google.gson.Gson;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ec2.Ec2Client;
import software.amazon.awssdk.services.ec2.model.*;
import software.amazon.awssdk.services.ec2.model.Tag;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.auth.credentials.InstanceProfileCredentialsProvider;
import software.amazon.awssdk.auth.credentials.ProfileCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.sqs.model.*;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AWS {
    private static S3Client s3;
    private static SqsClient sqs;
    private static Ec2Client ec2;

    public static Region region1 = Region.US_WEST_2;
    public static Region region2 = Region.US_EAST_1;

    // name of buckets and queues
    public static String ami = "ami-00e95a9222311e8ed";
    public static String jarbucket = "daher123456789jar"; 
    public static String local2Manager = "local2manager"; 
    public static String manager2Workers = "manager2workers"; 
    public static String workers2Manager = "workers2manager"; 
    public static String manager = "themanager"; 
    public static String worker = "theworker";
    public static String managerStart =  "#!/bin/bash\n"+
                                        "aws s3api get-object --bucket " + jarbucket + " --key myJar myJar.jar\n" +
                                        "sudo yum install java-1.8.0 -y\n"+
                                        "java -jar myJar.jar Manager\n";;   
    public static String workerStart ="#!/bin/bash\n"+
                                        "aws s3api get-object --bucket " + jarbucket + " --key myJar myJar.jar\n" +
                                        "sudo yum install java-1.8.0 -y\n"+
                                        "java -jar myJar.jar Worker\n";

    private static AWS instance;

    private AWS(boolean isLocal) {
        if(isLocal) {
            s3 = S3Client.builder().region(region1).credentialsProvider(ProfileCredentialsProvider.create()).build();
            sqs = SqsClient.builder().region(region1).credentialsProvider(ProfileCredentialsProvider.create()).build();
            ec2 = Ec2Client.builder().region(region2).credentialsProvider(ProfileCredentialsProvider.create()).build();
        }else{
            s3 = S3Client.builder().region(region1).credentialsProvider(InstanceProfileCredentialsProvider.create()).build();
            sqs = SqsClient.builder().region(region1).credentialsProvider(InstanceProfileCredentialsProvider.create()).build();
            ec2 = Ec2Client.builder().region(region2).credentialsProvider(InstanceProfileCredentialsProvider.create()).build();
        }
    }
    public static class InstanceHolder {
        public static AWS getInstance(boolean isLocal) {
            if (instance == null){
                instance = new AWS(isLocal);

            }
            return instance;
        }

    }
    public static String bucket = "mybucket"; 


    public void createBucketIfNotExists(String bucketName) {
        try {
            s3.createBucket(CreateBucketRequest
                    .builder()
                    .bucket(bucketName)
                    .createBucketConfiguration(
                            CreateBucketConfiguration.builder()
                                    .locationConstraint(BucketLocationConstraint.US_WEST_2)
                                    .build())
                    .build());
            s3.waiter().waitUntilBucketExists(HeadBucketRequest.builder()
                    .bucket(bucketName)
                    .build());
        } catch (S3Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public void deletethebucket(String bucketName){
        ListObjectsResponse response = s3.listObjects(ListObjectsRequest.builder().bucket(bucketName).build());
        List<S3Object> list  = response.contents();
        ArrayList<ObjectIdentifier> Delets = getTheDeletesObjects(list);
        try {
            s3.deleteObjects(DeleteObjectsRequest.builder().bucket(bucketName).delete(Delete.builder().objects(Delets).build()).build());
        }catch (S3Exception e){
            System.err.println(e.awsErrorDetails().errorMessage());
        }
        s3.deleteBucket(DeleteBucketRequest.builder().bucket(bucketName).build());
    }

    private ArrayList<ObjectIdentifier> getTheDeletesObjects(List<S3Object> list) {
        ArrayList<ObjectIdentifier> deletesRes = new ArrayList<>();
        for(S3Object object : list){
            deletesRes.add(ObjectIdentifier.builder().key(object.key()).build());
        }
        return deletesRes;
    }

    public void putObject(String data, String key, String bucketName) {
        s3.putObject(PutObjectRequest.builder().key(key).bucket(bucketName).build(),
                RequestBody.fromBytes(data.getBytes(StandardCharsets.UTF_8)));
    }


    public void putObject(Path path, String key, String bucketName) {
        s3.putObject(PutObjectRequest.builder().key(key).bucket(bucketName).build(), RequestBody.fromFile(path));
    }

    public List<ItemReview> getObject(String key, String bucketName) {
        Gson gson = new Gson();
        BufferedReader reader = new BufferedReader(new InputStreamReader(s3.getObject(GetObjectRequest.builder().key(key).bucket(bucketName).build())));
        List<ItemReview> list = new ArrayList<ItemReview>();
        String line;
        try {
            while ((line = reader.readLine()) != null) {
                list.add(gson.fromJson(line, ItemReview.class));
            }
            return list;
        } catch (IOException e) {
        }
        return null;
    }

    public Map<String, TheSentiment> getObject1(String key, String bucketName) {
        Gson gson = new Gson();
        BufferedReader reader = new BufferedReader(new InputStreamReader(s3.getObject(GetObjectRequest.builder().key(key).bucket(bucketName).build())));
        Map<String, TheSentiment> res = new HashMap<>();
        String line;
        try {
            while ((line = reader.readLine()) != null) {
                TheSentiment sentimentEntity = gson.fromJson(line, TheSentiment.class);
                res.put(sentimentEntity.reviewId, sentimentEntity);
            }
            return res;
        } catch (IOException e) {
        }
        return null;
    }

    public void LookOutTheManager(){
        Boolean createInstanse = true;
        DescribeInstancesRequest request = DescribeInstancesRequest.builder().build();
        DescribeInstancesResponse response = ec2.describeInstances(request);
        for(Reservation res : response.reservations()){
            for(Instance instance : res.instances()){
                String state = instance.state().name().toString().toLowerCase();
                Boolean check = state.equals("running") || state.equals("pending");
                if(check && instance.hasTags() && instance.tags().size() > 0 && instance.tags().get(0).value().equals(manager)){
                    createInstanse = true;   
                    break;
                }
            }
        }
        if(createInstanse)
            createEc2Instance(manager, managerStart, 1);
    }

    public void createEc2Instance(String instanceName, String init, int amount) {
        // Running the instance
        InstanceType type = instanceName.equals(worker) ? InstanceType.T2_LARGE : InstanceType.T2_MEDIUM;

        RunInstancesResponse response = ec2.runInstances(RunInstancesRequest.builder().maxCount(amount)
                .minCount(amount)
                .imageId(ami)
                .userData(Base64.getEncoder().encodeToString(init.getBytes()))
                .keyName("vockey")
                .iamInstanceProfile(IamInstanceProfileSpecification.builder().name("LabInstanceProfile").build())
                .instanceType(type)
                .build());
        List<Instance> instances = response.instances();
        Tag tag = Tag.builder().key("Name").value(instanceName).build();
        for(Instance instance : instances){
            if (!instance.state().name().toString().equals("terminated")) {
                CreateTagsRequest tagRequest = CreateTagsRequest.builder()
                        .resources(instance.instanceId())
                        .tags(tag)
                        .build();
                ec2.createTags(tagRequest);
            }
        }
    }

    public void stopTheEC2Instances(String name) {
        String currentToken = null;
        boolean isTerminated = false;
        try {
            do {
                DescribeInstancesResponse resp = ec2.describeInstances(DescribeInstancesRequest.builder().nextToken(currentToken).build());
                for (Reservation reservation : resp.reservations()) {
                    for (Instance instance : reservation.instances()) {
                        if (instance.tags().size() != 0){
                            isTerminated = instance.state().name().toString().equals("terminated");
                            if (!isTerminated && instance.tags().get(0).value().equals(name)) {
                                ec2.terminateInstances(TerminateInstancesRequest.builder().instanceIds(instance.instanceId()).build());
                            }
                        }
                    }
                }
                currentToken = resp.nextToken();
            } while (currentToken != null);

        } catch (Ec2Exception e) {
            System.err.println(e.awsErrorDetails().errorMessage());
            return;
        }
    }


    public void createSqsQueue(String queueName){
        CreateQueueRequest createQueueRequest = CreateQueueRequest.builder()
                .queueName(queueName)
                .build();
        sqs.createQueue(createQueueRequest);
    }
    public String getQueueUrl(String queueName){
        return sqs.getQueueUrl(GetQueueUrlRequest.builder().queueName(queueName).build()).queueUrl();
    }
    
    public boolean existQ(String name){
        try {
			sqs.getQueueUrl(GetQueueUrlRequest.builder().queueName(name).build()).queueUrl();
			return true;
		} catch (QueueDoesNotExistException e) {
			return false;
		}
    }
    public void deleteQueue(String queueName){
        sqs.deleteQueue(DeleteQueueRequest.builder().queueUrl(getQueueUrl(queueName)).build());
    }

    public void sendMessage(String queueName, String message){
        sqs.sendMessage(SendMessageRequest.builder().messageBody(message).queueUrl(getQueueUrl(queueName)).build());
    }

    public void deleteMessage(Message message, String queueName){
        sqs.deleteMessage(DeleteMessageRequest.builder().receiptHandle(message.receiptHandle()).queueUrl(getQueueUrl(queueName)).build());
    }

    public List<Message> receiveMessages(String queueName, int max) {
        return sqs.receiveMessage(ReceiveMessageRequest.builder()
                .queueUrl(getQueueUrl(queueName)).maxNumberOfMessages(max).build()).messages();
    }

    public void changeVisibility(String url, Message message, int time){
        sqs.changeMessageVisibility(ChangeMessageVisibilityRequest.builder().queueUrl(url).visibilityTimeout(time).receiptHandle(message.receiptHandle()).build());
    }
    private static String getScriptWorker(String jarbucket) {
        StringBuilder res = new StringBuilder();
        res.append("#!/bin/bash\n");
        res.append("aws s3api get-object --bucket " + jarbucket + " --key myJar myJar.jar\n");
        res.append("sudo yum install java-1.8.0 -y\n");
        res.append( "java -jar myJar.jar Manager\n");
        return res.toString();
    }

    private static String getScriptManager(String jarbucket) {
        StringBuilder res = new StringBuilder();
        res.append("#!/bin/bash\n");
        res.append("aws s3api get-object --bucket " + jarbucket + " --key myJar myJar.jar\n");
        res.append("sudo yum install java-1.8.0 -y\n");
        res.append( "java -jar myJar.jar Worker\n");
        return res.toString();
    }
    

}
