package org.example;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.source.doctree.SystemPropertyTree;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.Inet4Address;
import java.net.URL;
import java.net.URLConnection;
import java.nio.Buffer;
import java.nio.charset.StandardCharsets;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    private static final String baseURL="https://jsonplaceholder.typicode.com";
    public static void main(String[] args) throws IOException {

        BufferedReader reader =new BufferedReader(new InputStreamReader(System.in));
        int action;

        while(true){
            System.out.println("Hi Welcome to REST API CRUD APP!");
            System.out.println("Please Select What operation you want to perform...");
            System.out.println("Enter 1 : GET All Posts");
            System.out.println("Enter 2 : GET Post by ID");
            System.out.println("Enter 3 : Add new Post");
            System.out.println("Enter 4 : Update Post details by ID");
            System.out.println("Enter 5 : Update entire Post by ID with new data");
            System.out.println("Enter 6 : Delete Post by ID");

            action = Integer.parseInt(reader.readLine());

            System.out.println("Your response: "+action);

            switch(action){
                case 1 -> getAllPosts();
                case 2 -> getPostByID();
                case 3 -> addNewPost();
                case 4 -> updatePostDetailsByID();
                case 5 -> replacePostByID();
                case 6 -> deletePostByID();
            }

            System.out.println("************************************************************************");
        }
    }

    private static void deletePostByID() throws IOException{
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

        System.out.println("Enter Post ID :");
        int postId = Integer.parseInt(reader.readLine());

        String apiUrl = baseURL + "/posts/"+postId;

        URL url = new URL(apiUrl);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("DELETE");
        con.setRequestProperty("Accept","application/json");

        int status = con.getResponseCode();

        if(status == HttpURLConnection.HTTP_OK || status == HttpURLConnection.HTTP_NO_CONTENT ){
            System.out.println("Post deleted successfully (ID: " + postId + ")");
        } else {
            System.out.println("Failed to delete post. Status: " + status);
        }
    }

    private static void replacePostByID() throws IOException{
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

        System.out.println("Enter Post ID :");
        int postId = Integer.parseInt(reader.readLine());

        System.out.println("Enter New Title :");
        String newTitle = reader.readLine();

        System.out.println("Enter New Body :");
        String newBody = reader.readLine();

        System.out.println("Enter New User ID :");
        int userId = Integer.parseInt(reader.readLine());

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("title",newTitle);
        jsonObject.addProperty("body",newBody);
        jsonObject.addProperty("id",postId);
        jsonObject.addProperty("userId",userId);

        System.out.println(jsonObject);

        String apiUrl = baseURL + "/posts/"+postId;

        URL url = new URL(apiUrl);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("PUT");
        con.setRequestProperty("Content-Type","application/json; charset=UTF-8");
        con.setRequestProperty("Accept","application/json");
        con.setDoOutput(true);

            try(OutputStream os = con.getOutputStream()){
                os.write(jsonObject.toString().getBytes(StandardCharsets.UTF_8));
                os.flush();
            }

        reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;

        while((line = reader.readLine()) != null){
            response.append(line);
        }
        JsonObject responseObject = JsonParser.parseString(response.toString()).getAsJsonObject();
        System.out.println("User ID - " + responseObject.get("userId"));
        System.out.println("Post ID - " + responseObject.get("id"));
        System.out.println("Title - "+ responseObject.get("title"));
        System.out.println("Body - " + responseObject.get("body"));
        System.out.println("-----------------------------");


    }

    //PATCH Method is not natively supported by HttpURLConnection class, so overridden later to trick it...
    private static void updatePostDetailsByID() throws IOException{
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

        System.out.println("Enter Post ID :");
        int postId = Integer.parseInt(reader.readLine());

        System.out.println("Enter New Title :");
        String newTitle = reader.readLine();

        System.out.println("Enter New Body :");
        String newBody = reader.readLine();

        JsonObject jsonObject = new JsonObject();
        if(!newTitle.isEmpty())
            jsonObject.addProperty("title",newTitle);
        if(!newBody.isEmpty())
            jsonObject.addProperty("body",newBody);

        System.out.println(jsonObject);

        String apiUrl = baseURL + "/posts/"+postId;

        URL url = new URL(apiUrl);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("POST");
        con.setRequestProperty("X-HTTP-Method-Override", "PATCH");
        con.setRequestProperty("Content-Type","application/json; charset=UTF-8");
        con.setRequestProperty("Accept","application/json");
        con.setDoOutput(true);

        if(!jsonObject.isEmpty()){
            try(OutputStream os = con.getOutputStream()){
                os.write(jsonObject.toString().getBytes(StandardCharsets.UTF_8));
                os.flush();
            }
        }
        else{
            System.out.println("Nothing provided to update");
        }

        reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;

        while((line = reader.readLine()) != null){
            response.append(line);
        }
        JsonObject responseObject = JsonParser.parseString(response.toString()).getAsJsonObject();
        System.out.println("User ID - " + responseObject.get("userId"));
        System.out.println("Post ID - " + responseObject.get("id"));
        System.out.println("Title - "+ responseObject.get("title"));
        System.out.println("Body - " + responseObject.get("body"));
        System.out.println("-----------------------------");


    }

    private static void addNewPost() throws IOException{
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

        System.out.println("Enter User ID :");
        int userId = Integer.parseInt(reader.readLine());

        System.out.println("Enter Title :");
        String title = reader.readLine();

        System.out.println("Enter Body :");
        String body = reader.readLine();

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("userId",userId);
        jsonObject.addProperty("title",title);
        jsonObject.addProperty("body",body);

        String apiURL = baseURL + "/posts";
        URL url = new URL(apiURL);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("POST");
        con.setRequestProperty("Content-Type","application/json; charset=UTF-8");
        con.setRequestProperty("Accept","application/json");
        con.setDoOutput(true);

        try(OutputStream os = con.getOutputStream()){
            os.write(jsonObject.toString().getBytes(StandardCharsets.UTF_8));
            os.flush();
        }

        reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;

        while((line = reader.readLine()) != null){
            response.append(line);
        }
        JsonObject responseObject = JsonParser.parseString(response.toString()).getAsJsonObject();
        System.out.println("User ID - " + responseObject.get("userId"));
        System.out.println("Post ID - " + responseObject.get("id"));
        System.out.println("Title - "+ responseObject.get("title"));
        System.out.println("Body - " + responseObject.get("body"));
        System.out.println("-----------------------------");


    }

    private static void getPostByID() throws IOException{
        BufferedReader reader =new BufferedReader(new InputStreamReader(System.in));

        System.out.println("Enter the Post ID");
        int postId = Integer.parseInt(reader.readLine());

        String apiUrl = baseURL+"/posts/"+postId;

        URL url = new URL(apiUrl);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");

        reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;

        while((line = reader.readLine()) != null){
            response.append(line);
        }

        JsonObject responseObject = JsonParser.parseString(response.toString()).getAsJsonObject();
        System.out.println("User ID - " + responseObject.get("userId").getAsInt());
        System.out.println("Post ID - " + responseObject.get("id").getAsInt());
        System.out.println("Title - "+ responseObject.get("title").getAsString());
        System.out.println("Body - " + responseObject.get("body").getAsString());
        System.out.println("-----------------------------");

    }

    private static void getAllPosts() throws IOException {
        String apiUrl = baseURL + "/posts";

        URL url = new URL(apiUrl);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");

        BufferedReader reader =new BufferedReader(new InputStreamReader(con.getInputStream()));
        StringBuilder response =  new StringBuilder();
        String line;

        while((line = reader.readLine()) != null){
            response.append(line);
        }

        JsonArray responseArray = JsonParser.parseString(response.toString()).getAsJsonArray();
        for(JsonElement object : responseArray){
            JsonObject post = object.getAsJsonObject();
            System.out.println("User ID - " + post.get("userId").getAsInt());
            System.out.println("Post ID - " + post.get("id").getAsInt());
            System.out.println("Title - "+ post.get("title").getAsString());
            System.out.println("Body - " + post.get("body").getAsString());
            System.out.println("-----------------------------");
        }
    }
}