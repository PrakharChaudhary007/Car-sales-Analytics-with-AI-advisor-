package com.codehunt.carsales.controller;

import com.codehunt.carsales.commons.response.ApiResponse;
import com.codehunt.carsales.dto.MonthlyCountDto;
import com.codehunt.carsales.dto.UploadSalesResponse;
import com.codehunt.carsales.dto.YearlyCountDto;
import com.codehunt.carsales.service.CarSalesService;

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/car-sales") // api no. One
public class CarSalesController {

    private final CarSalesService salesService;

    public CarSalesController(CarSalesService salesService) {
        this.salesService = salesService;
    }

    @PostMapping("/upload-csv") // APi no. 2

    public ResponseEntity<ApiResponse<UploadSalesResponse>> uploadFile(@RequestParam("file") MultipartFile file) throws IOException {
        //file is available or not
        if(file.isEmpty()) {
            // res
            UploadSalesResponse response = new UploadSalesResponse(0,0,0);

            ApiResponse<UploadSalesResponse> apiResponse=new ApiResponse<UploadSalesResponse>(
              false,
              "File is empty",
              response,
              HttpStatus.BAD_REQUEST.value());

            return new ResponseEntity<ApiResponse<UploadSalesResponse>>(apiResponse, HttpStatus.BAD_REQUEST);
        }

        // res

        UploadSalesResponse response = salesService.uploadCsv(file);
        ApiResponse<UploadSalesResponse> apiResponse = getApiResponse(response);

        return   ResponseEntity.ok(apiResponse);
    }

    private static ApiResponse<UploadSalesResponse> getApiResponse(UploadSalesResponse response) {
        String message;
        boolean success;

        if(response.getFailedCount()==0){
            message="All records uploaded successfully";
            success=true;
        }
        else if(response.getSuccessCount()==0){
            message="All records fail to upload";
            success=false;
        }else{
            message="Uploaded with some errors"+response.getFailedCount()+" rows failed";
            success=false;
        }


        return new ApiResponse<>(success,message,response,HttpStatus.OK.value());
    }

    @GetMapping("/yearly-count") // Api no . 3
    public ResponseEntity<ApiResponse<List<YearlyCountDto>>> yearlyCount(){

        List<YearlyCountDto>  carCount = salesService.getYearlyCarsCount();
         ApiResponse<List<YearlyCountDto>> response = new ApiResponse<>(
                 true,"data read successfully",
                 carCount,
                 HttpStatus.OK.value()
         );


         return ResponseEntity.ok(response);
    }

    @GetMapping("/monthly-count") // Api No. 3
    public ResponseEntity<ApiResponse<List<MonthlyCountDto>>> monthlyCount(@RequestParam int year){
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Monthly Data Read Successfully",
                        salesService.getMonthlyCountByYear(year),
                        HttpStatus.OK.value()
                )
        );


    }

}
