package com.codehunt.carsales.service;

import org.jspecify.annotations.Nullable;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class AIQueryServiceImp implements AIQueryService{

    private final ChatClient chatClient;
    private final JdbcTemplate jdbcTemplate;
    public AIQueryServiceImp(ChatClient.Builder builder, JdbcTemplate jdbcTemplate ) {
        this.chatClient = builder.build();
        this.jdbcTemplate=jdbcTemplate;
    }

    @Override
    public String process(String question) {

            String sql = generateSql(question);

            if (sql.equalsIgnoreCase("INVALID")) {
                return "Only table-related questions allowed";
            }

            if (!isSafe(sql)) {
                return " Unsafe query";
            }

             try{
                 List<Map<String,Object>> result = jdbcTemplate.queryForList(sql);

                 if(result.isEmpty()){
                     return "No data found";
                 }
                 System.out.println(result);


                 return toNaturalLanguage(question,result);


             }catch (Exception e){
                 return "Query failed";
             }


    }

// Validation
        private boolean isSafe(String sql) {

            String lower = sql.toLowerCase();

            return lower.startsWith("select")
                    && !lower.contains("drop")
                    && !lower.contains("delete")
                    && !lower.contains("update")
                    && !lower.contains("insert");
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
                - Return only SQL(do not write anything like here is the or your sql query 
                
                Question:
                """ + question;


        return chatClient.prompt().user(propmt).call().content().trim();
    }

    private String toNaturalLanguage(String question, List<Map<String, Object>> result) {

        String prompt = """
        Convert database result into a human readable answer.
        
        User Question:
        """ + question + """
        
        
        DB Result:
        """ + result.toString() + """
        
        
        Rules:
        - Answer clearly (don't write too much)
        - Do not show JSON
        - Do not explain SQL
        """;

        return chatClient.prompt()
                .user(prompt)
                .call()
                .content()
                .trim();
    }




}
