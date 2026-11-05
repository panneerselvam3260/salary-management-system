import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  SalarySummaryResponse,
  SalaryGroupResponse
} from '../models/analytics.model';

@Injectable({
  providedIn: 'root'
})
export class AnalyticsService {

  private readonly apiUrl = `${environment.apiUrl}/api/v1/salary-analytics`;

  constructor(private http: HttpClient) {}

  getSalarySummary(): Observable<SalarySummaryResponse> {
    return this.http.get<SalarySummaryResponse>(
      `${this.apiUrl}/summary`
    );
  }

  getSalaryByDepartment(): Observable<SalaryGroupResponse[]> {
    return this.http.get<SalaryGroupResponse[]>(
      `${this.apiUrl}/by-department`
    );
  }

  getSalaryByCountry(): Observable<SalaryGroupResponse[]> {
    return this.http.get<SalaryGroupResponse[]>(
      `${this.apiUrl}/by-country`
    );
  }
}
