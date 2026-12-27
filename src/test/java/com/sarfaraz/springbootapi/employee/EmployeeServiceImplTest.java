package com.sarfaraz.springbootapi.employee;

import com.sarfaraz.springbootapi.exception.DuplicateEmployeeException;
import com.sarfaraz.springbootapi.exception.EmployeeNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    @Test
    void createEmployeeShouldSaveAndReturnEmployee() {
        EmployeeRequest request = new EmployeeRequest(
                "Amit Sharma",
                "amit@example.com",
                "Engineering",
                new BigDecimal("65000.00")
        );

        when(employeeRepository.existsByEmailIgnoreCase(request.email())).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> {
            Employee employee = invocation.getArgument(0);
            employee.setId(1L);
            return employee;
        });

        EmployeeResponse response = employeeService.createEmployee(request);

        assertEquals(1L, response.id());
        assertEquals("Amit Sharma", response.fullName());
        assertEquals("amit@example.com", response.email());
        assertEquals(new BigDecimal("65000.00"), response.salary());
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void createEmployeeShouldRejectDuplicateEmail() {
        EmployeeRequest request = new EmployeeRequest(
                "Amit Sharma",
                "amit@example.com",
                "Engineering",
                new BigDecimal("65000.00")
        );
        when(employeeRepository.existsByEmailIgnoreCase(request.email())).thenReturn(true);

        assertThrows(
                DuplicateEmployeeException.class,
                () -> employeeService.createEmployee(request)
        );
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void getEmployeeByIdShouldReturnEmployeeWhenFound() {
        Employee employee = new Employee();
        employee.setId(7L);
        employee.setFullName("Neha Verma");
        employee.setEmail("neha@example.com");
        employee.setDepartment("Platform");
        employee.setSalary(new BigDecimal("70000.00"));

        when(employeeRepository.findById(7L)).thenReturn(Optional.of(employee));

        EmployeeResponse response = employeeService.getEmployeeById(7L);

        assertEquals(7L, response.id());
        assertEquals("Neha Verma", response.fullName());
    }

    @Test
    void getEmployeeByIdShouldThrowWhenEmployeeDoesNotExist() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                EmployeeNotFoundException.class,
                () -> employeeService.getEmployeeById(99L)
        );
    }
}
