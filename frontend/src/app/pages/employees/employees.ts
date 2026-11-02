import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Employee } from '../../models/employee.model';
import { EmployeePageResponse, EmployeeService } from '../../services/employee';

@Component({
  selector: 'app-employees',
  standalone: true,
  imports: [DecimalPipe, FormsModule, ReactiveFormsModule],
  templateUrl: './employees.html',
  styleUrl: './employees.scss'
})
export class EmployeesComponent implements OnInit {

  employees: Employee[] = [];
  loading = false;
  error = '';

  search = '';
  department = '';
  country = '';

  sortBy = 'name';
  sortDirection = 'asc';

  showAddEmployeeModal = false;
  saving = false;
  isEditMode = false;

  selectedEmployeeId: number | null = null;

  employeeForm!: FormGroup;

  currentPage = 0;
  pageSize = 20;
  totalElements = 0;
  totalPages = 0;

    constructor(
      private employeeService: EmployeeService,
      private cdr: ChangeDetectorRef,
      private fb: FormBuilder
    ) {
      this.employeeForm = this.fb.group({
        employeeId: ['', Validators.required],
        name: ['', Validators.required],
        department: ['', Validators.required],
        jobTitle: ['', Validators.required],
        country: ['', Validators.required],
        salary: [null as number | null, [Validators.required, Validators.min(1)]],
        currency: ['', Validators.required]
      });
    }

  openAddEmployeeModal(): void {
    this.isEditMode = false;
    this.selectedEmployeeId = null;
    this.employeeForm.reset();
    this.showAddEmployeeModal = true;
  }

  editEmployee(employee: Employee): void {
    this.isEditMode = true;
    this.selectedEmployeeId = employee.id;
    this.showAddEmployeeModal = true;

    this.employeeForm.patchValue({
      employeeId: employee.employeeId,
      name: employee.name,
      department: employee.department,
      jobTitle: employee.jobTitle,
      country: employee.country,
      salary: employee.salary,
      currency: employee.currency
    });
  }

  deleteEmployee(employee: Employee): void {
    const confirmed = window.confirm(
      `Are you sure you want to delete ${employee.name} (${employee.employeeId})?`
    );

    if (!confirmed) {
      return;
    }

    this.employeeService.deleteEmployee(employee.id).subscribe({
      next: () => {
        if (this.employees.length === 1 && this.currentPage > 0) {
          this.currentPage--;
        }

        this.loadEmployees();
      },
      error: (err) => {
        console.error('Delete Employee Error:', err);
        this.error = 'Unable to delete employee.';
        this.cdr.detectChanges();
      }
    });
  }

  closeAddEmployeeModal(): void {
    this.showAddEmployeeModal = false;
    this.employeeForm.reset();
  }

  saveEmployee(): void {
    if (this.employeeForm.invalid) {
      this.employeeForm.markAllAsTouched();
      return;
    }

    this.saving = true;

    const employee = this.employeeForm.getRawValue() as Omit<Employee, 'id'>;

    const request = this.isEditMode
      ? this.employeeService.updateEmployee(this.selectedEmployeeId!, employee as Employee)
      : this.employeeService.createEmployee(employee as Employee);

    request.subscribe({
      next: () => {
        this.saving = false;
        this.showAddEmployeeModal = false;
        this.isEditMode = false;
        this.selectedEmployeeId = null;
        this.employeeForm.reset();
        this.loadEmployees();
      },
      error: (err) => {
        console.error('Save Employee Error:', err);
        this.saving = false;
        this.error = this.isEditMode
          ? 'Unable to update employee.'
          : 'Unable to create employee.';
        this.cdr.detectChanges();
      }
    });
  }

  goToPage(page: number): void {
    if (page < 0 || page >= this.totalPages) {
      return;
    }

    this.currentPage = page;
    this.loadEmployees();
  }

  previousPage(): void {
    this.goToPage(this.currentPage - 1);
  }

  nextPage(): void {
    this.goToPage(this.currentPage + 1);
  }

  getStartRecord(): number {
    if (this.totalElements === 0) {
      return 0;
    }

    return this.currentPage * this.pageSize + 1;
  }

  getEndRecord(): number {
    return Math.min(
      (this.currentPage + 1) * this.pageSize,
      this.totalElements
    );
  }
  ngOnInit(): void {
    this.loadEmployees();
  }

  loadEmployees(): void {
    this.loading = true;
    this.error = '';

    this.employeeService.getEmployees(
        this.currentPage,
        this.pageSize,
        this.search,
        this.department,
        this.country,
        this.sortBy,
        this.sortDirection
    ).subscribe({
      next: (response: EmployeePageResponse) => {
        this.employees = response.content;
        this.currentPage = response.page;
        this.pageSize = response.size;
        this.totalElements = response.totalElements;
        this.totalPages = response.totalPages;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Employee API Error:', err);
        this.error = 'Unable to load employees.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  applyFilters(): void {
    this.currentPage = 0;
    this.loadEmployees();
  }

  clearFilters(): void {
    this.search = '';
    this.department = '';
    this.country = '';
    this.sortBy = 'name';
    this.sortDirection = 'asc';
    this.currentPage = 0;
    this.loadEmployees();
  }
}