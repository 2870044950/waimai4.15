package com.sky.controller.user;

import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("userAIController")
@RequestMapping("/user/ai")
@Api(tags = "C端-AI智能导购接口")
public class AIController {
    private static final String API_URL = "https://open.bigmodel.cn/api/paas/v4/chat/completions";
    private static final String API_KEY = "b320e075c1ca4a228f86fce89db136b6.8RTqKBdxSlJDHXpL";

    @GetMapping("/recommend")
    @ApiOperation("向AI智能助手提问")
    public Result<String> recommend(String userMessage) {
        //我是四川人，无辣不欢，有什么招牌菜？
        //我今天感冒了，嗓子疼，推荐点吃的。
        JSONObject body = new JSONObject();
        body.put("model", "glm-4-flash");

        JSONArray messages = new JSONArray();
        // 放入系统提示词（人设）
        JSONObject systemMsg = new JSONObject();
        systemMsg.put("role", "system");
        String systemPrompt = "你现在是苍穹外卖的智能导购员。我们的招牌菜有：梅菜扣肉、宫保鸡丁、清炒西蓝花、水煮肉片、皮蛋瘦肉粥。" +
                "请根据用户的需求，用热情、贴心的语气推荐1-2道菜，并给出推荐理由。字数控制在100字以内。不要说废话。";
        systemMsg.put("content", systemPrompt);
        messages.add(systemMsg);
        // 放入用户说的话
        JSONObject userMsg = new JSONObject();
        userMsg.put("role", "user");
        userMsg.put("content", userMessage);
        messages.add(userMsg);

        body.put("messages", messages);

        try {
            // 3. 发送网络请求给大模型
            String response = HttpRequest.post(API_URL)
                    .header("Authorization", "Bearer " + API_KEY)
                    .header("Content-Type", "application/json")
                    .body(body.toJSONString())
                    .timeout(20000) //让程序耐心等20秒
                    .execute().body();

            // 4. 解析大模型返回的复杂 JSON，提取出里面回复的那句话
            JSONObject jsonObject = JSON.parseObject(response);
            JSONArray choices = jsonObject.getJSONArray("choices");
            String aiAnswer = choices.getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");

            // 5. 返回给前端小程序
            return Result.success(aiAnswer);

        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("AI小助手去摸鱼啦，请稍后再试！");
        }
    }
}