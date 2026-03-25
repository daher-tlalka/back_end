package com.assignment1;

public class App {
    public static void main(String[] args){
        if (args == null || args.length == 0){
            System.out.println("no arguments inserted");
            return;
        }

        if (args[0].equals("Worker")) { // run a worker instance locally
            Worker.main(new String[]{});
        } else if (args[0].equals("Manager")) { // run a manager instance locally
            Manager.main(new String[]{});
        } else {
            Local.main(args);
        }
    }
}
