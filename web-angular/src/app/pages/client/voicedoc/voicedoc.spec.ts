import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Voicedoc } from './voicedoc';

describe('Voicedoc', () => {
  let component: Voicedoc;
  let fixture: ComponentFixture<Voicedoc>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Voicedoc],
    }).compileComponents();

    fixture = TestBed.createComponent(Voicedoc);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
