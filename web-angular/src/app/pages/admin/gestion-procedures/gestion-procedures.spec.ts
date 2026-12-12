import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { GestionProcedures } from './gestion-procedures';

describe('GestionProcedures', () => {
  let component: GestionProcedures;
  let fixture: ComponentFixture<GestionProcedures>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GestionProcedures],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(GestionProcedures);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
