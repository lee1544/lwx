package com.example.lwx.web;

import com.example.lwx.dto.WrongWordVO;
import com.example.lwx.exception.ApiResponse;
import com.example.lwx.service.WrongBookService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/wrongbook")
@RequiredArgsConstructor
public class WrongBookController {

    private final WrongBookService wrongBookService;

    @GetMapping
    public ApiResponse<List<WrongWordVO>> list() {
        return ApiResponse.success(wrongBookService.listUnresolved());
    }

    /** 已消灭的历史错词 */
    @GetMapping("/resolved")
    public ApiResponse<List<WrongWordVO>> resolved() {
        return ApiResponse.success(wrongBookService.listResolved());
    }
}
