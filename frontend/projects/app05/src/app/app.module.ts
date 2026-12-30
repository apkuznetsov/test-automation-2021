import {NgModule} from '@angular/core';
import {BrowserModule} from '@angular/platform-browser';
import {FormsModule} from '@angular/forms';
import {CalculatorSharedModule} from 'calculator-shared';
import {AppComponent} from './app.component';

@NgModule({
  declarations: [AppComponent],
  imports: [BrowserModule, FormsModule, CalculatorSharedModule],
  providers: [],
  bootstrap: [AppComponent]
})
export class AppModule {
}
