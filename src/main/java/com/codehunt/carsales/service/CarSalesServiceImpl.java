package com.codehunt.carsales.service;

import com.codehunt.carsales.dto.MonthlyCountDto;
import com.codehunt.carsales.dto.UploadSalesResponse;
import com.codehunt.carsales.dto.YearlyCountDto;
import com.codehunt.carsales.entity.CarSales;
import com.codehunt.carsales.repository.CarSalesRepository;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CarSalesServiceImpl implements CarSalesService {


    private final CarSalesRepository repository;
    public CarSalesServiceImpl(CarSalesRepository repository) {
        this.repository = repository;
    }

    @Override
    public UploadSalesResponse uploadCsv(MultipartFile file) {

        List<CarSales> cars = new ArrayList<>();

        int failCount = 0;
        int totalRecords = 0;

        DateTimeFormatter dateFormatter =
                DateTimeFormatter.ofPattern("dd-MM-yyyy");
        try (BufferedReader reader = new BufferedReader
                (new InputStreamReader(
                        file.getInputStream(),
                StandardCharsets.UTF_8))) {

            //CSVFormat
            CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
                    .setHeader()    //Header
                    .setSkipHeaderRecord(true) //Skip(Not Treated as Data)
                    .setIgnoreHeaderCase(true) // Case-Insensitive
                    .setTrim(true)
                    .build(); // build

            CSVParser csvParser = CSVParser.parse(reader, csvFormat);
            for (CSVRecord record : csvParser) {

                totalRecords++;

                String carNumber = record.get("Car Number");

                boolean exists = repository.existsByCarNumber(carNumber);

                    if (exists) {
                        failCount++;
                        System.out.println("Duplicate Data Found" + carNumber);
                        continue;
                    }
                try {

                    CarSales carSales = new CarSales();
                    carSales.setCarNumber(record.get("Car Number"));
                    carSales.setBrand(record.get("Brand"));
                    carSales.setModel(record.get("Model"));
                    carSales.setColor(record.get("Color"));

                    carSales.setYear(Integer.parseInt(record.get("Year")));

                    carSales.setDateOfPurchase(
                            LocalDate.parse(record.get("Date of Purchase"),
                                    dateFormatter));
                    carSales.setTimeOfPurchase(LocalTime.parse(
                            record.get("Time of Purchase")));
                    carSales.setPrice(new BigDecimal(
                            record.get("Price (Rs)")));
                    carSales.setMileage(Double.parseDouble
                            (record.get("Mileage (km/l)")));
                    carSales.setEngine(Integer.parseInt(
                            record.get("Engine (cc)")));

                    carSales.setFuelType(record.get("Fuel Type"));
                    carSales.setPaymentMode(record.get("Payment Mode"));
                    carSales.setState(record.get("State"));
                    carSales.setCity(record.get("City"));
                    carSales.setCustomerName(record.get("Customer Name"));
                    carSales.setContactNumber(record.get("Contact Number"));
                    carSales.setEmail(record.get("Email"));

                    carSales.setWarrantyPeriod(
                            Integer.parseInt(record.get("Warranty Period (years)"))
                    );

                    cars.add(carSales);
                } catch (Exception e) {
                    failCount++;
                    System.out.println("Failed Row" + record.getRecordNumber());
                    e.printStackTrace();
                }
            }

            // save after processing all records

                if (!cars.isEmpty()) {
                    repository.saveAll(cars);
                }
        } catch (Exception exception) {

            throw new RuntimeException("Unable to Parse CSV:" + exception.getMessage());
        }

        int successCount = totalRecords - failCount;
        return new UploadSalesResponse(
                totalRecords,
                successCount,
                failCount);
    }

    @Override
    public List<YearlyCountDto> getYearlyCarsCount() {
        return repository.getYearlyCount();
    }

    @Override
    public List<MonthlyCountDto> getMonthlyCountByYear(int year) {

        List<MonthlyCountDto> data = repository.getMonthlyCountByYear(year);

        Map<Integer , Long> map = data.stream().collect(Collectors.toMap(
                MonthlyCountDto::month,
                MonthlyCountDto::count
        ));

        List<MonthlyCountDto> result = new ArrayList<>();

        for (int i = 0; i <= 12 ; i++) {
            result.add(new MonthlyCountDto(
                    i,
                    map.getOrDefault(i,0L)
            ));
        }

        return result;
    }
}

