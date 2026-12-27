package com.sarfaraz.springbootapi.employee;

import com.sarfaraz.springbootapi.exception.DuplicateEmployeeException;
import com.sarfaraz.springbootapi.exception.EmployeeNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        if (employeeRepository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateEmployeeException("An employee with this email already exists");
        }

        Employee employee = new Employee();
        applyRequest(employee, request);
        return EmployeeResponse.from(employeeRepository.save(employee));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getEmployees(String department, Pageable pageable) {
        Page<Employee> employees = (department == null || department.isBlank())
                ? employeeRepository.findAll(pageable)
                : employeeRepository.findAllByDepartmentIgnoreCase(department.trim(), pageable);

        return employees.map(EmployeeResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        return EmployeeResponse.from(findEmployee(id));
    }

    @Override
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {
        Employee employee = findEmployee(id);

        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new DuplicateEmployeeException("Another employee already uses this email");
        }

        applyRequest(employee, request);
        return EmployeeResponse.from(employeeRepository.save(employee));
    }

    @Override
    public void deleteEmployee(Long id) {
        Employee employee = findEmployee(id);
        employeeRepository.delete(employee);
    }

    private Employee findEmployee(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(
                        "Employee not found with id: " + id
                ));
    }

    private void applyRequest(Employee employee, EmployeeRequest request) {
        employee.setFullName(request.fullName().trim());
        employee.setEmail(request.email().trim().toLowerCase());
        employee.setDepartment(request.department().trim());
        employee.setSalary(request.salary());
    }
}
