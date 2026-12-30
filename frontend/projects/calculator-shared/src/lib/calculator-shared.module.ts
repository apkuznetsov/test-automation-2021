import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {InputsComponent} from './inputs.component';
import {RedblackgreenDirective} from './redblackgreen.directive';
import {RoundingPipe} from './rounding.pipe';

@NgModule({
  declarations: [InputsComponent, RedblackgreenDirective, RoundingPipe],
  imports: [CommonModule, FormsModule],
  exports: [InputsComponent, RedblackgreenDirective, RoundingPipe]
})
export class CalculatorSharedModule {
}
