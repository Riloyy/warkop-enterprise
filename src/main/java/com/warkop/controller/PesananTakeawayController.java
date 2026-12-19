package com.warkop.controller;

import com.warkop.entity.PesananTakeaway;
import com.warkop.model.ApiResponse;
import com.warkop.model.PaymentRequest;
import com.warkop.model.Status;
import com.warkop.service.PesananTakeawayService;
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
@RequestMapping("/pesanan-takeaway")
public class PesananTakeawayController {
    private static final Logger log = LoggerFactory.getLogger(PesananTakeawayController.class);

    @Autowired
    private PesananTakeawayService pesananTakeawayService;

    @GetMapping("/getAll")
    public HttpEntity getAllPesananTakeaway() {
        Status status = new Status();
        HttpStatus httpStatus = null;
        ApiResponse<List<PesananTakeaway>> response = new ApiResponse<>();
        try {
            response.setData(pesananTakeawayService.getAllPesananTakeaway());
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (Exception e) {
            log.error("Error getAllPesananTakeaway", e);
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        response.setStatus(status);
        return new ResponseEntity<>(response, httpStatus);
    }

    @GetMapping("/getById/{id}")
    public HttpEntity getPesananTakeawayById(@PathVariable Long id) {
        Status status = new Status();
        HttpStatus httpStatus = null;
        ApiResponse<PesananTakeaway> response = new ApiResponse<>();
        try {
            response.setData(pesananTakeawayService.getPesananTakeawayById(id));
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (ServiceException se) {
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
            httpStatus = HttpStatus.BAD_REQUEST;
        } catch (Exception e) {
            log.error("Error getPesananTakeawayById", e);
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        response.setStatus(status);
        return new ResponseEntity<>(response, httpStatus);
    }

    @PostMapping("/add")
    public HttpEntity addPesananTakeaway(@RequestBody PesananTakeaway pesanan) {
        Status status = new Status();
        HttpStatus httpStatus = null;
        try {
            pesananTakeawayService.savePesananTakeaway(pesanan);
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (ServiceException se) {
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
            httpStatus = HttpStatus.BAD_REQUEST;
        } catch (Exception e) {
            log.error("Error addPesananTakeaway", e);
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return new ResponseEntity<>(status, httpStatus);
    }

    @PutMapping("/update/{id}")
    public HttpEntity updatePesananTakeaway(@PathVariable Long id, @RequestBody PesananTakeaway pesanan) {
        Status status = new Status();
        HttpStatus httpStatus = null;
        try {
            pesananTakeawayService.updatePesananTakeaway(id, pesanan);
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (ServiceException se) {
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
            httpStatus = HttpStatus.BAD_REQUEST;
        } catch (Exception e) {
            log.error("Error updatePesananTakeaway", e);
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return new ResponseEntity<>(status, httpStatus);
    }

    @PutMapping("/bayar/{id}")
    public HttpEntity bayarPesananTakeaway(@PathVariable Long id,
                                           @RequestBody(required = false) PaymentRequest paymentRequest) {
        Status status = new Status();
        HttpStatus httpStatus = null;
        try {
            PesananTakeaway updated = (paymentRequest == null)
                    ? pesananTakeawayService.bayarPesananTakeaway(id)
                    : pesananTakeawayService.bayarPesananTakeaway(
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
            log.error("Error bayarPesananTakeaway", e);
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return new ResponseEntity<>(status, httpStatus);
    }

    @DeleteMapping("/deleteById/{id}")
    public HttpEntity deletePesananTakeawayById(@PathVariable Long id) {
        Status status = new Status();
        HttpStatus httpStatus = null;
        try {
            pesananTakeawayService.deletePesananTakeawayById(id);
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (ServiceException se) {
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
            httpStatus = HttpStatus.BAD_REQUEST;
        } catch (Exception e) {
            log.error("Error deletePesananTakeawayById", e);
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return new ResponseEntity<>(status, httpStatus);
    }
}
