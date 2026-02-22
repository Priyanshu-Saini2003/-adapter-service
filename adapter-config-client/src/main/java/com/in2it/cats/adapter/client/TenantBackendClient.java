package com.in2it.cats.adapter.client;

import java.util.HashMap;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "CoreCommunicator", url = "${acltenant.client.url}")
public interface TenantBackendClient {

    @GetMapping(value = "/get_product_list")
    HashMap<String, Object> getProductList(@RequestHeader("TBClient") String header, @RequestParam("tenant_id") Long tenantId);


}
