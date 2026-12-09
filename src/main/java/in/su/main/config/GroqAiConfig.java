package in.su.main.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GroqAiConfig {
	@Bean(name = "openAiChatClient")
	public ChatClient openAiChatModel(OpenAiChatModel chatModel) {
		return ChatClient.builder(chatModel).build();
	}
}
