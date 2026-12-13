import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Historique } from './historique';

describe('Historique', () => {
  it('should create', async () => {
    await TestBed.configureTestingModule({
      imports: [Historique],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    expect(TestBed.createComponent(Historique).componentInstance).toBeTruthy();
  });
});
