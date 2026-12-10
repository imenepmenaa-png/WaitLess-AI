import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PrendreTicket } from './prendre-ticket';

describe('PrendreTicket', () => {
  let component: PrendreTicket;
  let fixture: ComponentFixture<PrendreTicket>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PrendreTicket],
    }).compileComponents();

    fixture = TestBed.createComponent(PrendreTicket);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
