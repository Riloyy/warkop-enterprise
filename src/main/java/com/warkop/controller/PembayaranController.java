package com.warkop.controller;

import com.warkop.entity.Pembayaran;
import com.warkop.model.ApiResponse;
import com.warkop.model.Status;
import com.warkop.service.PembayaranService;
import com.warkop.service.ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/pembayaran")
public class PembayaranController {
    private static final Logger log = LoggerFactory.getLogger(PembayaranController.class);

    @Autowired
    private PembayaranService pembayaranService;

    @GetMapping("/getAll")
    public HttpEntity getAllPembayaran() {
        Status status = new Status();
        HttpStatus httpStatus;
        ApiResponse<List<Pembayaran>> response = new ApiResponse<>();
        try {
            response.setData(pembayaranService.getAllPembayaran());
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (Exception e) {
            log.error("Error getAllPembayaran", e);
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        response.setStatus(status);
        return new ResponseEntity<>(response, httpStatus);
    }

    @GetMapping("/getById/{id}")
    public HttpEntity getPembayaranById(@PathVariable Long id) {
        Status status = new Status();
        HttpStatus httpStatus;
        ApiResponse<Pembayaran> response = new ApiResponse<>();
        try {
            response.setData(pembayaranService.getPembayaranById(id));
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (ServiceException se) {
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
            httpStatus = HttpStatus.BAD_REQUEST;
        } catch (Exception e) {
            log.error("Error getPembayaranById", e);
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        response.setStatus(status);
        return new ResponseEntity<>(response, httpStatus);
    }

    @GetMapping("/by-pesanan")
    public HttpEntity getPembayaranByPesanan(@RequestParam String jenis, @RequestParam Long pesananId) {
        Status status = new Status();
        HttpStatus httpStatus;
        ApiResponse<List<Pembayaran>> response = new ApiResponse<>();
        try {
            response.setData(pembayaranService.getPembayaranByPesanan(jenis, pesananId));
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (Exception e) {
            log.error("Error getPembayaranByPesanan", e);
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        response.setStatus(status);
        return new ResponseEntity<>(response, httpStatus);
    }
}
