# ⛰️ Genting Highlands Tourism Guide
An AI tourism guide chatbot that helps visitors discover attractions, food, accomodation, and travel tips for you next Genting Highlands trip.

## Team
|                 Name                 | GitHub username |          Role           |
|--------------------------------------|-----------------|-------------------------|
|  Muhammad Muhsin Bin Faridul Atras   |    Muhsi125     |       Team Leader       |
|       Imann Shaizmy Bin Zaedy        |  imannshaizmy   |    Domain Specialist    |
|   Muhammad Arief Zariq Bin Zuraidi   |   AriefZariq    |   Front End Developer   |
|   Wan Mohamad Iqman Bin Wan Sujairi  |    waniqmnn     |   Back End Developer    |

## Domain and dataset
The project focuses on **Local Tourism**, specifically Genting Highlands, Pahang, Malaysia. The dataset consists of 30 question-and-answer (Q&A) pairs covering tourist attractions, transportation, accommodation, dining, weather, theme parks and travel recommendations.

The dataset was custom-prepared using tourism information from official sources, including Tourism Malaysia, Resorts World Genting and Genting SkyWorlds. It is stored in CSV format with two main columns: Question and Answer, which serve as the chatbot's knowledge base for providing tourism-related information to visitors.

## Architecture
The chatbot follows a retrieval-based approach integrated with a Generative AI API to provide tourism information.

System workflow:
1. The user submits a question through the website's chatbot interface.
2. The backend receives the question and searches the tourism dataset for relevant information.
3. Relevant dataset information is retrieved and included in the prompt sent to the Gemini API.
4. Gemini generates a response using the retrieved information and its general knowledge.
5. The backend returns the generated response to the frontend.
6. The chatbot displays the response to the user.

Simplified architecture flow:

<img width="3568" height="328" alt="image" src="https://github.com/user-attachments/assets/2da124e8-a576-4ab8-9c37-253e733585b7" />

## Model
The project uses *Google Gemini 3.1 Flash-Lite* through the Gemini API to generate conversational responses. Gemini was selected because it provides natural language understanding and response generation, allowing the chatbot to answer tourism-related questions in a conversational manner. The retrieved dataset information is supplied to Gemini as additional context to help provide answers based on the project's tourism knowledge base. The chatbot can also use general knowledge to elaborate on answers when relevant information is not available in the dataset. The chatbot supports English and Bahasa Melayu and is designed to provide concise, user-friendly responses.

## How to run
Requirements
- Java Development Kit (JDK)
- Visual Studio Code
- Internet connection
- Gemini API key

Setup
1. Clone or download the project repository.
2. Open the project folder in Visual Studio Code.
3. Create a .env file in the project root directory.
4. Configure the environment variables:

	"GEMINI_API_KEY=XXX"  
	"GEMINI_MODEL=gemini-3.1-flash-lite"  
	"DATA_PATH=data/genting-highlands-dataset.csv"   
	"PORT=8080"

5. Ensure Java is installed and available in the system PATH.
6. Open the VS Code terminal in the project directory.
7. Run the application using:

	".\run.bat"

8. Once the server starts successfully, open the website in your browser:

	"http://localhost:8080"

## Demo
The demonstration showcases the chatbot's ability to answer tourism-related questions, retrieve relevant information from the dataset, and provide AI-generated responses to assist visitors in planning their trips to Genting Highlands.

Website:    https://genting-highlands-ai-tourism-guide-kxky.onrender.com/  
Demo Video:   https://youtu.be/ghm8zppA4wc?si=XxjbiKL6GKGR6Tex    
Screenshots:   

<img width="945" height="508" alt="image" src="https://github.com/user-attachments/assets/9723bc48-41a2-4343-8618-6781b45930ad" />    

## Limitations
|  No.   | Limitation |          Description           |
|--------|-----------------|-------------------------|
|   1.   | No Online Booking | The chatbot cannot make hotel reservations, restaurant bookings, theme park reservations, or other tourism-related bookings directly. |
|   2.   | No Online Payment | The chatbot cannot process payments, purchase tickets, handle refunds, or perform financial transactions. |
|   3.   | No Live Traffic Monitoring | The chatbot cannot monitor actual traffic conditions or provide real-time traffic updates. It only provides traffic predictions based on school holidays, public holidays, and festive seasons. |
|   4.   | No Live Crowd Monitoring | The chatbot cannot detect or display the actual number of visitors at tourist attractions. It only provides crowd predictions based on peak seasons and holidays. |
|   5.   | No Image Recognition | The chatbot cannot accept image uploads or identify tourist attractions and locations through pictures. |
|   6.   | Limited Language Support | The chatbot cannot communicate in languages other than English and Bahasa Melayu. |
|   7.   | No Physical Tour Guide Services | The chatbot cannot accompany tourists, provide on-site guidance, or physically assist visitors during their trips. |
|   8.   | No Emergency Response | The chatbot cannot provide emergency assistance, medical treatment, or direct communication with emergency response teams. |
|   9.   | No Voice Interaction |	The chatbot cannot accept voice commands or provide spoken responses. Communication is limited to text-based interactions. |
|   10.  | Limited Tourism Coverage | The chatbot cannot provide comprehensive tourism information for destinations outside Genting Highlands. |

## GenAI use
Generative AI tools including *Gemini AI*, *Claude*, and *ChatGPT* were used as coding assistants during the development of the Genting Highlands Tourism Guide chatbot to assist with code development, debugging, and implementation of the chatbot functionalities. The generated code and suggestions were reviewed, tested, and edited by the team to ensure they met the project's requirements.

Generative AI Usage Declaration: [GenAI Declaration Form](https://falling-hill-232.linkyhost.page)

