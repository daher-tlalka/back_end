package com.assignment1;
import com.google.gson.Gson;
import software.amazon.awssdk.services.sqs.model.Message;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.*;

public class Worker {

    final static AWS aws = AWS.InstanceHolder.getInstance(false);
    static sentimentAnalysisHandler sentimentAnalysisHandler = new sentimentAnalysisHandler();
    static namedEntityRecognitionHandler namedEntityRecognitionHandler = new namedEntityRecognitionHandler();

    public static void main(String[] args) {
        while (true) {
            // Getting message from manager
            List<Message> reviewList = aws.receiveMessages(aws.manager2Workers, 1);
            if (reviewList != null && reviewList.size() > 0) {
                try {
                    WaitingMessagesWorker WaitingMessagesWorker = new WaitingMessagesWorker(reviewList.get(0), aws.manager2Workers);
                    ExecutorService pool = Executors.newFixedThreadPool(1);
                    CompletableFuture<Void> f = new CompletableFuture<Void>();
                    f.runAsync(WaitingMessagesWorker, pool);

                    WorkerReview ReviewSendsWorker = new Gson().fromJson(reviewList.get(0).body(), WorkerReview.class);
                    
                    // reading the file and searching for the review
                    List<ItemReview> items = aws.getObject(ReviewSendsWorker.filePath, ReviewSendsWorker.bucket);
                    Review review = null;
                    ItemReview item = items.get(ReviewSendsWorker.place);
                    for (Review rev : item.reviews) {
                        if (rev.id.equals(ReviewSendsWorker.id)) {
                            review = rev;
                            break;
                        }
                    }
                    if(review == null){
                        throw new IOException("review not Here!");
                    }
                    
                    // Processing the review to calculate sentiment and entity
                    int sentiment = sentimentAnalysisHandler.findSentiment(review.text);
                    String Entity = namedEntityRecognitionHandler.printEntities(review.text);
                    TheSentiment result = new TheSentiment(review.id, sentiment, Entity, ReviewSendsWorker.filePath);
                    
                    // sending result to Manager
                    aws.sendMessage(ReviewSendsWorker.queueurl, result.toString());
                    aws.deleteMessage(reviewList.get(0), aws.manager2Workers);
                    WaitingMessagesWorker.terminate = true;
                    
                } catch (Exception e) {
                    System.out.println("Something went wrong in Worker: " + e);
                    e.printStackTrace();
                }
            } else {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
