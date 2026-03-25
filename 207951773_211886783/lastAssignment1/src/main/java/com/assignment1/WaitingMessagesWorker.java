package com.assignment1;
 import software.amazon.awssdk.services.sqs.model.Message;

public class WaitingMessagesWorker implements Runnable{
    final static AWS aws = AWS.InstanceHolder.getInstance(false);
    private Message massage;
    public boolean terminate = false;
    private String queueUrl;

    public WaitingMessagesWorker(Message massage, String queueUrl) {
        this.queueUrl = queueUrl;
        this.massage = massage;
    }

    public void run() {
        while (true) {
            if (terminate) {
                aws.deleteMessage(massage, queueUrl);
                break;
            } else {
                aws.changeVisibility(aws.getQueueUrl(queueUrl), this.massage, 22);
            }
        }
    }

}
