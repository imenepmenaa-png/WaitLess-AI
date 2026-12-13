import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { AgentProfil } from './agent-profil';

describe('AgentProfil', () => {
  it('should create', async () => {
    await TestBed.configureTestingModule({
      imports: [AgentProfil],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    expect(TestBed.createComponent(AgentProfil).componentInstance).toBeTruthy();
  });
});
