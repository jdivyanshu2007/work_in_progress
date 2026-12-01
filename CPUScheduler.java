// Online Java Compiler (Editor)
// Write and run Java online using this editor.

/*
import java.util.ArrayList;
import java.util.Queue;
import java.util.LinkedList;

class Graph{
    ArrayList<ArrayList<Integer>> createGraph(){
        int n = 3;
        int m = 2;
        ArrayList<ArrayList<Integer>> adj = new ArrayList<>();
        for(int i = 0 ; i <= n ; i++){
            adj.add(new ArrayList<>());
        }
        //edge 1-->2
        adj.get(1).add(2);
        adj.get(2).add(1);

        //edge 2-->3
        adj.get(3).add(2);
        adj.get(2).add(3);
        return adj;
    }
    void bruteForceTraversal(int n , int m , ArrayList<ArrayList<Integer>> adj){
        for(int i = 1 ; i <= n ; i++){
            for(int j = 0 ; j < adj.get(i).size() ; j++){
                System.out.println(i + "-->" + adj.get(i).get(j) + " ");
            }
            System.out.println();
        }
    }
    void bfs(int n , ArrayList<ArrayList<Integer>> adj){
        boolean[] visited = new boolean[n+1];
        Queue<Integer> q = new LinkedList<Integer>();
        Integer node = 1;
        q.add(node);
        System.out.println(node);
        visited[node] = true;
        while(!q.isEmpty()){
            node = q.poll();
            for(Integer i : adj.get(node)){
                if(visited[i] == false){
                    visited[i] = true;
                    q.add(i);
                    System.out.println(i);
                }
            }
        }
    }
    static void dfsOfGraph(Integer node , ArrayList<ArrayList<Integer>> adj , boolean[] vis , ArrayList<Integer> list){
        vis[node] = true;
        list.add(node);
        for(int i : adj.get(node)){
            if(vis[i] == false){
                dfsOfGraph(i,adj,vis,list);
            }
        }
        
    }
    ArrayList<Integer> dfs(int n , ArrayList<ArrayList<Integer>> adj){
        int node = 1;
        boolean[] vis = new boolean[n+1];
        ArrayList<Integer> list = new ArrayList<Integer>();
        dfsOfGraph(node,adj,vis,list);
        return list;
    }
}
class Main {
    public static void main(String[] args) {
        Graph graph = new Graph();
        ArrayList<ArrayList<Integer>> adj = graph.createGraph();
        graph.bruteForceTraversal(3,2,adj);
        graph.bfs(3,adj);
        System.out.println(graph.dfs(3,adj));
    }
}
*/

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;

class Process {
    String pid;
    int arrival, burst, remaining;
    int completion, turnaround, waiting;

    Process(String pid, int arrival, int burst) {
        this.pid = pid;
        this.arrival = arrival;
        this.burst = burst;
        this.remaining = burst;
    }
}

class Segment {
    String pid;
    int start, end;

    Segment(String pid, int start, int end) {
        this.pid = pid;
        this.start = start;
        this.end = end;
    }
}

public class CPUScheduler extends JFrame {

    JTextField arrivalField, burstField, quantumField;
    JComboBox<String> algorithm;
    JTable table;
    DefaultTableModel model;
    JTextArea output;

    ArrayList<Process> processes = new ArrayList<>();

    CPUScheduler() {
        setTitle("CPU Scheduling Simulator");
        setSize(850, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Input panel
        JPanel input = new JPanel(new FlowLayout());

        arrivalField = new JTextField(5);
        burstField = new JTextField(5);
        quantumField = new JTextField("2", 4);

        JButton addButton = new JButton("Add Process");

        input.add(new JLabel("Arrival Time:"));
        input.add(arrivalField);
        input.add(new JLabel("Burst Time:"));
        input.add(burstField);
        input.add(addButton);

        input.add(new JLabel("Algorithm:"));

        algorithm = new JComboBox<>(new String[]{
            "FCFS", "SJF", "Round Robin"
        });

        input.add(algorithm);
        input.add(new JLabel("Quantum:"));
        input.add(quantumField);

        add(input, BorderLayout.NORTH);

        // Process table
        model = new DefaultTableModel(
            new String[]{"PID", "Arrival Time", "Burst Time",
                         "Completion", "Turnaround", "Waiting"}, 0
        );

        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom panel
        JPanel bottom = new JPanel(new BorderLayout());

        JButton runButton = new JButton("Run Scheduler");
        output = new JTextArea(10, 50);
        output.setEditable(false);

        bottom.add(runButton, BorderLayout.NORTH);
        bottom.add(new JScrollPane(output), BorderLayout.CENTER);

        add(bottom, BorderLayout.SOUTH);

        // Add process event
        addButton.addActionListener(e -> addProcess());

        // Run scheduler event
        runButton.addActionListener(e -> runScheduler());

        setLocationRelativeTo(null);
        setVisible(true);
    }

    void addProcess() {
        try {
            int at = Integer.parseInt(arrivalField.getText());
            int bt = Integer.parseInt(burstField.getText());

            if (at < 0 || bt <= 0) {
                throw new NumberFormatException();
            }

            String pid = "P" + (processes.size() + 1);

            processes.add(new Process(pid, at, bt));

            model.addRow(new Object[]{
                pid, at, bt, "-", "-", "-"
            });

            arrivalField.setText("");
            burstField.setText("");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this, "Enter valid arrival and positive burst times."
            );
        }
    }

    void runScheduler() {
        if (processes.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Add processes first!");
            return;
        }

        ArrayList<Process> list = new ArrayList<>();

        for (Process p : processes) {
            list.add(new Process(p.pid, p.arrival, p.burst));
        }

        ArrayList<Segment> gantt = new ArrayList<>();

        String selected = (String) algorithm.getSelectedItem();

        try {
            if (selected.equals("FCFS")) {
                fcfs(list, gantt);
            } else if (selected.equals("SJF")) {
                sjf(list, gantt);
            } else {
                int q = Integer.parseInt(quantumField.getText());

                if (q <= 0) throw new NumberFormatException();

                roundRobin(list, gantt, q);
            }

            displayResults(list, gantt);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this, "Enter a valid positive time quantum."
            );
        }
    }

    // FIRST COME FIRST SERVE
    void fcfs(ArrayList<Process> list,
              ArrayList<Segment> gantt) {

        list.sort(Comparator.comparingInt(p -> p.arrival));

        int time = 0;

        for (Process p : list) {

            if (time < p.arrival) {
                gantt.add(new Segment("IDLE", time, p.arrival));
                time = p.arrival;
            }

            int start = time;
            time += p.burst;

            p.completion = time;

            gantt.add(new Segment(p.pid, start, time));
        }

        calculateTimes(list);
    }

    // SHORTEST JOB FIRST (NON-PREEMPTIVE)
    void sjf(ArrayList<Process> list,
             ArrayList<Segment> gantt) {

        int time = 0;
        int completed = 0;

        while (completed < list.size()) {

            Process shortest = null;

            for (Process p : list) {

                if (p.completion == 0 && p.arrival <= time) {

                    if (shortest == null ||
                        p.burst < shortest.burst ||
                        (p.burst == shortest.burst &&
                         p.arrival < shortest.arrival)) {

                        shortest = p;
                    }
                }
            }

            if (shortest == null) {
                int next = Integer.MAX_VALUE;

                for (Process p : list) {
                    if (p.completion == 0) {
                        next = Math.min(next, p.arrival);
                    }
                }

                gantt.add(new Segment("IDLE", time, next));
                time = next;
                continue;
            }

            int start = time;
            time += shortest.burst;

            shortest.completion = time;

            gantt.add(new Segment(shortest.pid, start, time));

            completed++;
        }

        calculateTimes(list);
    }

    // ROUND ROBIN
    void roundRobin(ArrayList<Process> list,
                    ArrayList<Segment> gantt,
                    int quantum) {

        list.sort(Comparator.comparingInt(p -> p.arrival));

        Queue<Process> queue = new LinkedList<>();

        int time = 0;
        int index = 0;
        int completed = 0;

        while (completed < list.size()) {

            if (queue.isEmpty() && index < list.size()
                && time < list.get(index).arrival) {

                int next = list.get(index).arrival;
                gantt.add(new Segment("IDLE", time, next));
                time = next;
            }

            while (index < list.size() &&
                   list.get(index).arrival <= time) {

                queue.add(list.get(index));
                index++;
            }

            Process p = queue.poll();

            if (p == null) continue;

            int start = time;
            int execution = Math.min(quantum, p.remaining);

            time += execution;
            p.remaining -= execution;

            gantt.add(new Segment(p.pid, start, time));

            // Add newly arrived processes
            while (index < list.size() &&
                   list.get(index).arrival <= time) {

                queue.add(list.get(index));
                index++;
            }

            if (p.remaining > 0) {
                queue.add(p);
            } else {
                p.completion = time;
                completed++;
            }
        }

        calculateTimes(list);
    }

    // CALCULATE TURNAROUND AND WAITING TIME
    void calculateTimes(ArrayList<Process> list) {

        for (Process p : list) {

            p.turnaround = p.completion - p.arrival;

            p.waiting = p.turnaround - p.burst;
        }
    }

    // DISPLAY RESULTS
    void displayResults(ArrayList<Process> list,
                        ArrayList<Segment> gantt) {

        model.setRowCount(0);

        double totalWT = 0;
        double totalTAT = 0;

        for (Process p : list) {

            model.addRow(new Object[]{
                p.pid,
                p.arrival,
                p.burst,
                p.completion,
                p.turnaround,
                p.waiting
            });

            totalWT += p.waiting;
            totalTAT += p.turnaround;
        }

        StringBuilder chart = new StringBuilder();

        chart.append("GANTT CHART\n\n");

        for (Segment s : gantt) {
            chart.append("| ").append(s.pid).append(" ");
        }

        chart.append("|\n");

        if (!gantt.isEmpty()) {
            chart.append(gantt.get(0).start);

            for (Segment s : gantt) {
                chart.append("\t").append(s.end);
            }
        }

        chart.append("\n\nAverage Waiting Time: ")
             .append(String.format("%.2f",
                 totalWT / list.size()));

        chart.append("\nAverage Turnaround Time: ")
             .append(String.format("%.2f",
                 totalTAT / list.size()));

        output.setText(chart.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CPUScheduler());
    }
}

