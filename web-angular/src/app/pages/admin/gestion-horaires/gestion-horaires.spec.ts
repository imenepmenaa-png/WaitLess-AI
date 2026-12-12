import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { GestionHoraires } from './gestion-horaires';

describe('GestionHoraires', () => {
  let component: GestionHoraires;
  let fixture: ComponentFixture<GestionHoraires>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GestionHoraires],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(GestionHoraires);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
