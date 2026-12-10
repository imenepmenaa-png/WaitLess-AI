import { ComponentFixture, TestBed } from '@angular/core/testing';
import { AgentFile } from './agent-file';

describe('AgentFile', () => {
  let component: AgentFile;
  let fixture: ComponentFixture<AgentFile>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AgentFile],
    }).compileComponents();

    fixture = TestBed.createComponent(AgentFile);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
