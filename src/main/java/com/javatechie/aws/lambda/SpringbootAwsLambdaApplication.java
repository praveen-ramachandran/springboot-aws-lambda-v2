package com.javatechie.aws.lambda;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.s3.AmazonS3;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.UUID;
import java.util.function.Function;

@SpringBootApplication
public class SpringbootAwsLambdaApplication {

    @Bean
    public Function<SQSEvent, Void> writeSiteMapFiles(AmazonS3 amazonS3) {
        return (event) -> {
            event.getRecords().forEach(msg -> {
                String fileName = msg.getBody().toUpperCase() + ".xml";
                String fileContent = msg.getBody().toUpperCase();
                String bucketName = "codeforfun-s3"; // Replace with your bucket name
                try {
                    // Upload file content as an object to S3
                    amazonS3.putObject(bucketName, fileName, fileContent);
                    System.out.println("File uploaded: " + fileName);
                } catch (AmazonServiceException e) {
                    System.err.println("Error uploading file to S3: " + e.getErrorMessage());
                }
            });
            return null; // Since AWS Lambda does not use the return value for SQS-triggered functions
        };
    }


    @Bean
    public Function<String ,String> upperCase() {
        return (input) -> input.toUpperCase();
    }


    public static void main(String[] args) {
        SpringApplication.run(SpringbootAwsLambdaApplication.class, args);
    }

}
