package org.example.ex_05.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/employee")
public class EmployeeController {

     @GetMapping("/salary")
     public ResponseEntity<?> getSalaryInfo() {
         return ResponseEntity.ok(Map.of(
                 "status", "Thành công",
                 "data", "Thông tin lương mặt của nhân viên tháng này là 25,000,000 VND"
         ));
     }
}
