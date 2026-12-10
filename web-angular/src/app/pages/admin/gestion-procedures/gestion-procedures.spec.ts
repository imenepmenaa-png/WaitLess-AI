import { ComponentFixture, TestBed } from '@angular/core/testing';
import { GestionProcedures } from './gestion-procedures';

describe('GestionProcedures', () => {
  let component: GestionProcedures;
  let fixture: ComponentFixture<GestionProcedures>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GestionProcedures],
    }).compileComponents();

    fixture = TestBed.createComponent(GestionProcedures);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
