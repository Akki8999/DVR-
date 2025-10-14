<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Live Camera Stream - Fetch Based</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            text-align: center;
            background-color: #f4f4f4;
            margin: 0;
            padding: 0;
        }
        h1 {
            color: #333;
            margin-top: 20px;
        }
        #cameraStream {
            width: 640px;
            height: 480px;
            border: 1px solid #000;
            background-color: #000;
        }
        #loading {
            font-size: 18px;
            color: #666;
            margin-top: 20px;
        }
        #error {
            color: red;
            font-size: 16px;
            display: none;
        }
        p {
            font-size: 18px;
            color: #333;
        }
    </style>
</head>
<body>

    <h1>Live Camera Stream</h1>

    <div id="loading">Loading stream...</div>

    <img id="cameraStream" alt="Camera Stream" width="640" height="480" />

    <div id="error">Failed to load stream. Please try again later.</div>

    <p>Live streaming from the camera via Fetch API.</p>

    <script>
        async function startStream() {
            try {
                const response = await fetch("${pageContext.request.contextPath}/api/dhauha/stream");

                if (!response.ok) {
                    throw new Error("Network response was not ok");
                }

                const reader = response.body.getReader();

                const stream = new ReadableStream({
                    start(controller) {
                        function push() {
                            reader.read().then(({ done, value }) => {
                                if (done) {
                                    controller.close();
                                    return;
                                }
                                controller.enqueue(value);
                                push();
                            });
                        }
                        push();
                    }
                });

                const newResponse = new Response(stream);
                const blob = await newResponse.blob();
                const url = URL.createObjectURL(blob);

                document.getElementById("cameraStream").src = url;
                document.getElementById("loading").style.display = "none";
            } catch (error) {
                console.error("Stream error:", error);
                document.getElementById("loading").style.display = "none";
                document.getElementById("error").style.display = "block";
            }
        }

        window.onload = startStream;
    </script>

</body>
</html>
