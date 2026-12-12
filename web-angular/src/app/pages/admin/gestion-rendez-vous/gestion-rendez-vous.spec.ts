import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { GestionRendezVous } from './gestion-rendez-vous';

describe('GestionRendezVous', () => {
  let component: GestionRendezVous;
  let fixture: ComponentFixture<GestionRendezVous>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GestionRendezVous],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(GestionRendezVous);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
