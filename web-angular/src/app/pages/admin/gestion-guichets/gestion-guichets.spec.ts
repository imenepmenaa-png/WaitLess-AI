import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { GestionGuichets } from './gestion-guichets';

describe('GestionGuichets', () => {
  let component: GestionGuichets;
  let fixture: ComponentFixture<GestionGuichets>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GestionGuichets],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(GestionGuichets);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
