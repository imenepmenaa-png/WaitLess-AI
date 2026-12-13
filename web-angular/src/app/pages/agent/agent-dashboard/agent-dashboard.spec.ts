import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { AgentDashboard } from './agent-dashboard';

describe('AgentDashboard', () => {
  it('should create', async () => {
    await TestBed.configureTestingModule({
      imports: [AgentDashboard],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    expect(TestBed.createComponent(AgentDashboard).componentInstance).toBeTruthy();
  });
});
