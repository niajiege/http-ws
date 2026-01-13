package com.dhj;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/http")
@CrossOrigin
public class HttpLongController {

    //http长连接接口(keep-Alive默认开启)
    @GetMapping("/longConn")
    public Map<String,String> longConn(){
        //模拟耗时处理(验证连接不中断)
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            //noinspection CallToPrintStackTrace
            e.printStackTrace();
        }
        System.out.println("已接收请求");
        HashMap<String, String> result = new HashMap<>();
        result.put("msg","服务端被动响应（HTTP长连接)");
        result.put("time", LocalTime.now().toString());
        return result;
    }

}
