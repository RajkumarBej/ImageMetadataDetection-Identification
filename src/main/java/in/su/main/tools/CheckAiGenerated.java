package in.su.main.tools;

public record CheckAiGenerated(boolean generated, String reason) {}

//@Component
//public class CheckAiGenerated {
//	
//	
//	@Tool(description = "Record whether the supplied image is likely AI-generated or AI-enhanced.")
//	public boolean checkAiGenerated(@ToolParam(description = "True if the image is assessed as likely AI-generated or AI-enhanced; otherwise false.") boolean generated) {
//		services.setAiGenerated(generated);
//		System.out.println("Generated: "+generated);
//		return generated;
//	}
//}
