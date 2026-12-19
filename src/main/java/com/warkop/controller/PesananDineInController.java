package com.warkop.controller;

import com.warkop.entity.PesananDineIn;
import com.warkop.model.ApiResponse;
import com.warkop.model.PaymentRequest;
import com.warkop.model.Status;
import com.warkop.service.PesananDineInService;
import com.warkop.service.ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/pesanan-dine-in")
public class PesananDineInController {
    private static final Logger log = LoggerFactory.getLogger(PesananDineInController.class);

    @Autowired
    private PesananDineInService pesananDineInService;

    @GetMapping("/getAll")
    public HttpEntity getAllPesananDineIn() {
        Status status = new Status();
        HttpStatus httpStatus = null;
        ApiResponse<List<PesananDineIn>> response = new ApiResponse<>();
        try {
            response.setData(pesananDineInService.getAllPesananDineIn());
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (Exception e) {
            log.error("Error getAllPesananDineIn", e);
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        response.setStatus(status);
        return new ResponseEntity<>(response, httpStatus);
    }

    @GetMapping("/getById/{id}")
    public HttpEntity getPesananDineInById(@PathVariable Long id) {
        Status status = new Status();
        HttpStatus httpStatus = null;
        ApiResponse<PesananDineIn> response = new ApiResponse<>();
        try {
            response.setData(pesananDineInService.getPesananDineInById(id));
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (ServiceException se) {
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
            httpStatus = HttpStatus.BAD_REQUEST;
        } catch (Exception e) {
            log.error("Error getPesananDineInById", e);
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        response.setStatus(status);
        return new ResponseEntity<>(response, httpStatus);
    }

    @PostMapping("/add")
    public HttpEntity addPesananDineIn(@RequestBody PesananDineIn pesanan) {
        Status status = new Status();
        HttpStatus httpStatus = null;
        try {
            pesananDineInService.savePesananDineIn(pesanan);
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (ServiceException se) {
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
            httpStatus = HttpStatus.BAD_REQUEST;
        } catch (Exception e) {
            log.error("Error addPesananDineIn", e);
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return new ResponseEntity<>(status, httpStatus);
    }

    @PutMapping("/update/{id}")
    public HttpEntity updatePesananDineIn(@PathVariable Long id, @RequestBody PesananDineIn pesanan) {
        Status status = new Status();
        HttpStatus httpStatus = null;
        try {
            pesananDineInService.updatePesananDineIn(id, pesanan);
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (ServiceException se) {
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
            httpStatus = HttpStatus.BAD_REQUEST;
        } catch (Exception e) {
            log.error("Error updatePesananDineIn", e);
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return new ResponseEntity<>(status, httpStatus);
    }

    @PutMapping("/bayar/{id}")
    public HttpEntity bayarPesananDineIn(@PathVariable Long id,
                                         @RequestBody(required = false) PaymentRequest paymentRequest) {
        Status status = new Status();
        HttpStatus httpStatus = null;
        try {
            PesananDineIn updated = (paymentRequest == null)
                    ? pesananDineInService.bayarPesananDineIn(id)
                    : pesananDineInService.bayarPesananDineIn(
                            id, paymentRequest.getMetodePembayaran(), paymentRequest.getUangBayar());
            httpStatus = HttpStatus.OK;
            String metodeLabel = updated.getMetodePembayaran() != null ? " via " + updated.getMetodePembayaran() : "";
            status.setResponseMessage("Pembayaran pesanan " + updated.getNomorPesanan() + metodeLabel + " berhasil dikonfirmasi Lunas");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (ServiceException se) {
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
            httpStatus = HttpStatus.BAD_REQUEST;
        } catch (Exception e) {
            log.error("Error bayarPesananDineIn", e);
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return new ResponseEntity<>(status, httpStatus);
    }

    @DeleteMapping("/deleteById/{id}")
    public HttpEntity deletePesananDineInById(@PathVariable Long id) {
        Status status = new Status();
        HttpStatus httpStatus = null;
        try {
            pesananDineInService.deletePesananDineInById(id);
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (ServiceException se) {
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
            httpStatus = HttpStatus.BAD_REQUEST;
        } catch (Exception e) {
            log.error("Error deletePesananDineInById", e);
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return new ResponseEntity<>(status, httpStatus);
    }
}
