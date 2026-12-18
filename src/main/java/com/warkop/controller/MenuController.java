package com.warkop.controller;

import com.warkop.entity.Menu;
import com.warkop.model.ApiResponse;
import com.warkop.model.Status;
import com.warkop.service.MenuService;
import com.warkop.service.ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpEntity;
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
@RequestMapping("/menu")
public class MenuController {
    private final static Logger log = LoggerFactory.getLogger(MenuController.class);

    @Autowired
    private MenuService menuService;

    @GetMapping("/getAll")
    public HttpEntity getAllMenu() {
        Status status = new Status();
        HttpStatus httpStatus = null;
        ApiResponse<List<Menu>> response = new ApiResponse<>();
        try {
            response.setData(menuService.getAllMenu());
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (Exception e) {
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            e.printStackTrace();
        }
        response.setStatus(status);
        return new ResponseEntity<>(response, httpStatus);
    }

    @GetMapping("/getById/{id}")
    public HttpEntity getMenuById(@PathVariable Long id) {
        Status status = new Status();
        HttpStatus httpStatus = null;
        ApiResponse<Menu> response = new ApiResponse<>();
        try {
            response.setData(menuService.getMenuById(id));
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (ServiceException se) {
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
            httpStatus = HttpStatus.BAD_REQUEST;
        } catch (Exception e) {
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            e.printStackTrace();
        }
        response.setStatus(status);
        return new ResponseEntity<>(response, httpStatus);
    }

    @PostMapping(value = "/add")
    public HttpEntity addMenu(@RequestBody Menu menu) {
        Status status = new Status();
        HttpStatus httpStatus = null;
        try {
            menuService.saveMenu(menu);
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (ServiceException se) {
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
            httpStatus = HttpStatus.BAD_REQUEST;
        } catch (Exception e) {
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            e.printStackTrace();
        }
        return new ResponseEntity<>(status, httpStatus);
    }

    @PutMapping(value = "/update/{id}")
    public HttpEntity updateMenu(@PathVariable Long id, @RequestBody Menu menu) {
        Status status = new Status();
        HttpStatus httpStatus = null;
        try {
            menuService.updateMenu(id, menu);
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (ServiceException se) {
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
            httpStatus = HttpStatus.BAD_REQUEST;
        } catch (Exception e) {
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            e.printStackTrace();
        }
        return new ResponseEntity<>(status, httpStatus);
    }

    @DeleteMapping(value = "/deleteById/{id}")
    public HttpEntity deleteMenuById(@PathVariable Long id) {
        Status status = new Status();
        HttpStatus httpStatus = null;
        try {
            menuService.deleteMenuById(id);
            httpStatus = HttpStatus.OK;
            status.setResponseMessage("Success");
            status.setResponseCode(HttpStatus.OK.value());
        } catch (ServiceException se) {
            status.setResponseCode(HttpStatus.BAD_REQUEST.value());
            status.setResponseMessage(se.getMessage());
            httpStatus = HttpStatus.BAD_REQUEST;
        } catch (Exception e) {
            status.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            status.setResponseMessage("We are having server's problem. Sorry for this inconvenience");
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            e.printStackTrace();
        }
        return new ResponseEntity<>(status, httpStatus);
    }
}
