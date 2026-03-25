package com.jap.springboot.leat_japa_and_hibernmate;

import org.antlr.v4.runtime.misc.Pair;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.relational.core.sql.In;

import java.io.*;
import java.nio.file.*;
import java.util.*;

import java.io.BufferedReader;
import java.util.*;

@SpringBootApplication
public class LeatJapaAndHibernmateApplication {
//	public static String getRes(int[] nums, int target){
//		if(nums.length == 0) return "no numbers";
//		StringBuilder ans = new StringBuilder();
//		ans.append(target);
//		ans.append(" = ");
//		for(int n : nums){
//			if(n == target){
//				ans.append(n);
//				return ans.toString();
//			}
//		}
//		char[] ops = {'+', '-', '*', '/'};
//		for(int i = 0; i < nums.length; i++){
//			for(int j = 0; j < nums.length; j++){
//				if(i == j) continue;
//				String res = checkTwo(nums[i], nums[j],target);
//				if(res != null){
//					ans.append(res);
//					return ans.toString();
//				}
//				for(int k = 0; k < nums.length; k++){
//					if(k == i || k == j) continue;
//					res = checkThree(nums[i], nums[j], nums[k], ops, target);
//					if(res != null){
//						ans.append(res);
//						return ans.toString();
//					}
//				}
//			}
//		}
//		return "no solution for "+ target;
//	}
//	public static int getVal(int n1, int n2, char op){
//		if(op == '+') return n1 + n2;
//		else if(op == '-') return n1 - n2;
//		else if(op == '*') return n1 * n2;
//		return n1 / n2;
//	}
//	public static String checkThree(int n1, int n2, int n3, char[] ops, int t){
//		StringBuilder ans = new StringBuilder();
//		for(char op1 : ops){
//			int val = getVal(n1, n2, op1);
//			for(char op2 : ops){
//				int res = getVal(val, n3, op2);
//				if(res == t){
//					ans.append(n1);
//					ans.append(" "+op1 +" ");
//					ans.append(n2);
//					int oper1 = op1 == '+' || op1 == '-' ? 0 : 1;
//					int oper2 = op2 == '+' || op2 == '-' ? 0 : 1;
//					if(oper1 < oper2){
//						String s = ans.toString();
//						ans = new StringBuilder("(");
//						ans.append(s);
//						ans.append(")");
//					}
//					ans.append(" "+op2+" ");
//					ans.append(n3);
//					return ans.toString();
//				}
//			}
//		}
//		return null;
//	}
//	public static String checkTwo(int n1, int n2, int t){
//		if(n1 + n2 == t) return n1 + " + " + n2;
//		else if(n1 * n2 == t) return n1 + " * " + n2;
//		else if((double) (n1 / n2) == (double) t) return n1 + " / " + n2;
//		else if((double) (n2 / n1) == (double) t) return n2 + " / " + n1;
//		else if(n1 - n2 == t) return n1 + " - " + n2;
//		else if(n2 - n1 == t) return n2 + " - " + n1;
//		return null;
//	}
//	public static List<Node> getUsers(Path logs) throws IOException {
//		Map<String, Integer> m = new HashMap<>();
//		try(BufferedReader br = Files.newBufferedReader(logs)){
//			String line;
//			while((line = br.readLine()) != null){
//				String date = line.substring(0, 10);
//				m.put(date, m.getOrDefault(date, 0) + 1);
//			}
//		}
//        PriorityQueue<Node> q = new PriorityQueue<>(Comparator.comparingInt(a -> a.action));
//		for(String key : m.keySet()){
//			q.add(new Node(key, m.get(key)));
//		}
//		List<Node> ans = new ArrayList<>();
//		while(!q.isEmpty()){
//			ans.add(q.poll());
//		}
//		return ans;
//	}
	public static Map<String, Map<String, Integer>> getUser(Path path) throws IOException{
		Map<String, Map<String, Integer>> m = new HashMap<>();
		try(BufferedReader br = Files.newBufferedReader(path)){
			String line;
			while((line = br.readLine()) != null){
				String[] parts = line.trim().split(" ");
				String date = parts[0].substring(0, 10);
				String name = parts[1];
				if(parts.length < 3) continue;
				Map<String, Integer> map = m.getOrDefault(name, new HashMap<>());
				map.put(date, map.getOrDefault(date, 0) + 1);
				m.put(name, map);
			}
		}
		return m;
	}
//	public static List<String> getInvalid(Path path) throws IOException {
//		Set<String> s = new HashSet<>();
//		Map<String, List<Tran>> m = new HashMap<>();
//		try(BufferedReader br = Files.newBufferedReader(path)){
//			String line;
//			while((line = br.readLine()) != null){
//				String[] parts = line.trim().split("\\s+");
//				String name = parts[0];
//				int time = Integer.parseInt(parts[1]);
//				int amount = Integer.parseInt(parts[2]);
//				String city = parts[3];
//				if(amount > 1000){
//					s.add(line);
//					continue;
//				}
//				List<Tran> l = new ArrayList<>();
//				if(m.containsKey(name)){
//					l = m.get(name);
//					for(Tran t : l){
//						if(!t.city.equals(city) && Math.abs(t.time - time) < 60){
//							s.add(line);
//							s.add(t.str);
//						}
//					}
//				}else{
//					l.add(new Tran(name, time, amount, city, line));
//					m.put(name, l);
//				}
//
//
//			}
//		}
//		return new ArrayList<>(s);
//	}
	public static void main(String[] args) throws IOException {
        Path path = Paths.get("file.txt");
		int[] numbers = {9,4,1,50,25,6,29,43,134,812};
		String s = getRes(numbers, 4915);
		System.out.println(s);
    }
//	public static void main(String[] args) {
//		SpringApplication.run(LeatJapaAndHibernmateApplication.class, args);
//	}

}
class Tran{
	String name;
	int time;
	int amount;
	String city;
	String str;
	public Tran(String name, int time, int amount, String city, String str){
		this.name = name;
		this.time = time;
		this.amount = amount;
		this.city = city;
		this.str = str;
	}
}
class Node{
	String key;
	int action;
	public  Node(String user, int action){
		this.key = user;
		this.action = action;
	}
}