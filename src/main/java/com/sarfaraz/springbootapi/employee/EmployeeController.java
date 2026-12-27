package com.sarfaraz.springbootapi.employee;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/employees")
@SecurityRequirement(name = "bearerAuth")
public class EmployeeController {
    private final EmployeeService employeeService;
    public EmployeeController(EmployeeService employeeService){this.employeeService=employeeService;}
    @PostMapping public ResponseEntity<EmployeeResponse> createEmployee(@Valid @RequestBody EmployeeRequest request){return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.createEmployee(request));}
    @GetMapping public ResponseEntity<Page<EmployeeResponse>> getEmployees(@RequestParam(required=false) String department,@PageableDefault(size=10,sort="id",direction=Sort.Direction.ASC) Pageable pageable){return ResponseEntity.ok(employeeService.getEmployees(department,pageable));}
    @GetMapping("/{id}") public ResponseEntity<EmployeeResponse> getEmployeeById(@PathVariable Long id){return ResponseEntity.ok(employeeService.getEmployeeById(id));}
    @PutMapping("/{id}") public ResponseEntity<EmployeeResponse> updateEmployee(@PathVariable Long id,@Valid @RequestBody EmployeeRequest request){return ResponseEntity.ok(employeeService.updateEmployee(id,request));}
    @DeleteMapping("/{id}") public ResponseEntity<Void> deleteEmployee(@PathVariable Long id){employeeService.deleteEmployee(id);return ResponseEntity.noContent().build();}
}
