package in.su.main.servlets;

import org.springframework.ui.Model;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface MetadataServices {
	public void ImageMetadataExtraction(HttpServletRequest req, Model model);
	public void findGPSCodinate(HttpServletRequest req, HttpServletResponse res, String s, Model model);
	public void generateJSON(String str1, String str2);
	public String aiFormattedResponseGeneration(String aiResponse);
}
