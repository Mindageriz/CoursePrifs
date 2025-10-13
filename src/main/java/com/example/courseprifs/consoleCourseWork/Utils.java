package com.example.courseprifs.consoleCourseWork;

import com.example.courseprifs.model.User;

import java.io.*;

public class Utils {
    public static void writeUserToFile(User user) {
        ObjectOutputStream out = null;
        try(var file = new FileOutputStream("o.txt")) {
            out = new ObjectOutputStream(new BufferedOutputStream(file));
            out.writeObject(user);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void writeBoltToFile(Bolt bolt) {
        ObjectOutputStream out = null;
        try {
            out = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream("database.txt")));
            out.writeObject(bolt);
        }catch (IOException e) {
            e.printStackTrace();
        }finally {
            if(out != null) {
                try {
                    out.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static Bolt readBoltFromFile() {
        ObjectInputStream in = null;
        Bolt bolt = null;
        try{
            in = new ObjectInputStream(new BufferedInputStream(new FileInputStream("database.txt")));
            bolt = (Bolt) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return bolt;
    }
}
