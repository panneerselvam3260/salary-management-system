import { Component } from '@angular/core';
import { EmployeesComponent } from './pages/employees/employees';

@Component({
  selector: 'app-root',
  imports: [EmployeesComponent],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App {
}