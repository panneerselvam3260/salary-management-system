import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Employee } from '../models/employee.model';
import { environment } from '../../environments/environment';

export interface EmployeePageResponse {
  content: Employee[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

@Injectable({
  providedIn: 'root'
})
export class EmployeeService {

  private readonly apiUrl = `${environment.apiUrl}/api/v1/employees`;

  constructor(private http: HttpClient) {}

  getEmployees(
    page: number = 0,
    size: number = 20,
    search: string = '',
    department: string = '',
    country: string = '',
    sortBy: string = 'name',
    sortDirection: string = 'asc'
  ): Observable<EmployeePageResponse> {

    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sortBy', sortBy)
      .set('sortDirection', sortDirection);

    if (search.trim()) {
      params = params.set('search', search.trim());
    }

    if (department.trim()) {
      params = params.set('department', department.trim());
    }

    if (country.trim()) {
      params = params.set('country', country.trim());
    }

    return this.http.get<EmployeePageResponse>(this.apiUrl, { params });
  }

  getEmployee(id: number): Observable<Employee> {
    return this.http.get<Employee>(`${this.apiUrl}/${id}`);
  }

  createEmployee(employee: Employee): Observable<Employee> {
    return this.http.post<Employee>(this.apiUrl, employee);
  }

  updateEmployee(id: number, employee: Employee): Observable<Employee> {
    return this.http.put<Employee>(`${this.apiUrl}/${id}`, employee);
  }

  deleteEmployee(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}