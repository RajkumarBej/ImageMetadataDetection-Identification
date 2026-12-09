const fileInput = document.getElementById("file");
const uploadText = document.getElementById("upload-text");


if (fileInput && uploadText) {
    fileInput.addEventListener("change", function () {
		const file = this.files[0];
        if (this.files.length > 0) {
            uploadText.textContent = file.name;
			uploadText.style.color = "red";
        } else {
            uploadText.textContent = "UPLOAD AN IMG FILE";
        }
    });
}