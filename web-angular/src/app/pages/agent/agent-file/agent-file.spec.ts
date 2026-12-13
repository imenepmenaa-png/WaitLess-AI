import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { AgentFile } from './agent-file';

describe('AgentFile', () => {
  it('should create', async () => {
    await TestBed.configureTestingModule({
      imports: [AgentFile],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    expect(TestBed.createComponent(AgentFile).componentInstance).toBeTruthy();
  });
});
