package com.codehunt.carsales.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AIQueryServiceImp implements AIQueryService{

    private final ChatClient chatClient;

    public AIQueryServiceImp(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public String process(String question) {
        return generateSql(question);
    }

    private String generateSql(String question){

        String propmt = """
                You are a SQL generator.
                
                Table: car_sales
                Column: id, brand , car_number , city , color, contact_number, customer_name, date_of_purchase, email,engine,fuel_type,milage,model,payment_mode,price,state,time_of_purchase,warranty_period,year
                
                Rules:
                - Only Select queries 
                -Use only given columns
                -if not related , return : INVALID
                - Return only SQL
                
                Question:
                """ + question;


        return chatClient.prompt().user(propmt).call().content().trim();
    }
}
