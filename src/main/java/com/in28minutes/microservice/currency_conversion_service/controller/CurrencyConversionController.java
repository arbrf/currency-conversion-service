package com.in28minutes.microservice.currency_conversion_service.controller;

import com.in28minutes.microservice.currency_conversion_service.CurrencyConversion;
import com.in28minutes.microservice.currency_conversion_service.CurrencyExchangeProxy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;


@RestController
public class CurrencyConversionController {
    @Autowired
   private CurrencyExchangeProxy currencyExchangeProxy;


    @GetMapping("currency-conversion/from/{from}/to/{to}/quantity/{quantity}")
    public CurrencyConversion getCurrencyCovnersionGeneric(
            @PathVariable String from,
            @PathVariable String to,
            @PathVariable BigDecimal quantity){
        System.out.println("Currecny Conversion Controller called");
        HashMap<String,String> uriVariables=new HashMap<>();
        uriVariables.put("from",from);
        uriVariables.put("to",to);

        ResponseEntity<CurrencyConversion> conversionResponseEntity =
                new RestTemplate().getForEntity("http://localhost:8001/currency-exchange/from/{from}/to/{to}",

                CurrencyConversion.class, uriVariables);
        System.out.println(conversionResponseEntity);
        CurrencyConversion currencyConversion = conversionResponseEntity.getBody();
        System.out.println(currencyConversion.getConversionMultiple());
        return  new CurrencyConversion(currencyConversion.getId(), from,to,quantity,currencyConversion.getConversionMultiple(),quantity.multiply(currencyConversion.getConversionMultiple()),currencyConversion.getEnvironment()+" Rest Template");

    }

    @GetMapping("currency-conversion-feign/from/{from}/to/{to}/quantity/{quantity}")
    public CurrencyConversion getCurrencyCovnersionFeign(
            @PathVariable String from,
            @PathVariable String to,
            @PathVariable BigDecimal quantity){
        System.out.println("Currecny Conversion Feign Controller called");
        CurrencyConversion currencyConversion = currencyExchangeProxy.retrieveExchangeValues(from,to);
        System.out.println(currencyConversion.getConversionMultiple());
        return  new CurrencyConversion(currencyConversion.getId(), from,to,quantity,currencyConversion.getConversionMultiple(),quantity.multiply(currencyConversion.getConversionMultiple()),currencyConversion.getEnvironment()+" Rest Template");

    }


}
