# Salary Management System — Requirements

## 1. Goal

Build a web-based salary management system for ACME's HR team to manage salary information for approximately 10,000 employees across multiple countries.

The system will replace the current spreadsheet-based process with a centralized application that allows HR managers to maintain employee salary information and understand how the organization pays its employees.

## 2. Primary User

**HR Manager**

The HR Manager needs to:

- View employee and salary information.
- Add new employees.
- Update employee and salary information.
- Remove employees when necessary.
- Search and filter employees efficiently.
- Understand payroll and salary trends across the organization.

## 3. Core Features

### Employee Management

The system will allow HR managers to:

- View a paginated list of employees.
- View an individual employee's details.
- Add a new employee.
- Edit employee information and salary.
- Delete an employee.
- Search employees by name or employee ID.
- Filter employees by country and department.
- Sort employees by relevant fields such as name and salary.

Each employee will contain information such as:

- Employee ID
- Name
- Department
- Job title
- Country
- Salary
- Currency

### Salary Analytics

The dashboard will provide useful salary insights including:

- Total number of employees.
- Total payroll.
- Average salary.
- Minimum and maximum salary.
- Salary statistics grouped by department.
- Salary statistics grouped by country.

These insights are intended to help HR answer common questions about how employees are compensated across the organization.

### Data Volume

The application will include a seed process that generates **10,000 employees** so that the system can be evaluated with a realistic amount of data.

Search, filtering, sorting, and pagination will be performed efficiently on the backend rather than loading the entire employee dataset into the browser.

## 4. Validation and Error Handling

The application will validate important business data.

Examples include:

- Employee ID must be unique.
- Required employee fields cannot be empty.
- Salary must be greater than zero.
- Country, department, and currency must contain valid supported values.
- Invalid requests should return clear and consistent error responses.

The UI should provide understandable validation and error messages to the HR Manager.

## 5. Non-Functional Requirements

The system should:

- Remain responsive while working with 10,000 employee records.
- Use server-side pagination, filtering, and sorting.
- Have a clean and maintainable code structure.
- Include automated tests for core business functionality.
- Provide consistent API validation and error handling.
- Be easy for another developer to understand and run locally.
- Be deployable as a fully functional web application.

## 6. Out of Scope

The following capabilities will deliberately not be included in the initial version:

### Authentication and Role-Based Access Control

The assessment identifies the HR Manager as the primary user but does not define authentication or authorization requirements. Authentication is therefore excluded from the initial scope so development can focus on the core salary-management problem.

In a production system, authentication and role-based permissions would be essential.

### Payroll Processing

The application manages salary information but will not calculate taxes, deductions, bonuses, payslips, or salary payments.

These involve country-specific payroll rules and significantly expand the domain beyond salary management.

### Currency Conversion

Employee salaries will retain their assigned currency. Automatic conversion between currencies will not be implemented because exchange-rate providers and conversion rules are not specified.

Therefore, salary analytics that aggregate monetary amounts should avoid combining different currencies into a misleading single value and should instead be grouped appropriately by currency where necessary.

### Salary History

The initial version will store the employee's current salary only.

Historical salary changes and effective-dated compensation records could be introduced in a future version.

### Bulk Excel Import/Export

Although the existing process uses spreadsheets, automated Excel migration/import/export is not part of the initial version because no file format or migration requirements were provided.

This could be added later if HR needs to migrate existing salary records.

## 7. Success Criteria

The solution will be considered successful when an HR Manager can:

1. Manage employee salary information through the web application.
2. Efficiently search, filter, sort, and navigate approximately 10,000 employee records.
3. View useful salary and payroll insights.
4. Receive clear feedback for invalid operations.
5. Use the deployed application without relying on spreadsheets for the supported workflows.

The implementation should favor simplicity, maintainability, correctness, and clear engineering decisions over unnecessary architectural complexity.