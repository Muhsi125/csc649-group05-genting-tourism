# Genting Tourism Guide
An AI tourism guide chatbot that helps visitors discover attractions, food, accomodation, and travel tips for you next Genting Highlands trip

## Team
|                 Name                 | GitHub username |          Role           |
|--------------------------------------|-----------------|-------------------------|
|  Muhammad Muhsin Bin Faridul Atras   |    Muhsi125     |       Team Leader       |
|       Imann Shaizmy Bin Zaedy        |  imannshaizmy   |    Domain Specialist    |
|   Muhammad Arief Zariq Bin Zuraidi   |   Zarique22     |   Front End Developer   |
|   Wan Mohamad Iqman Bin Wan Sujairi  |    waniqmnn     |   Back End Developer    |

## Domain and dataset
The project focuses on **Local Tourism**, specifically Genting Highlands, Pahang, Malaysia. The dataset consists of 30 question-and-answer (Q&A) pairs covering tourist attractions, transportation, accommodation, dining, weather, theme parks and travel recommendations.

The dataset was custom-prepared using tourism information from official sources, including Tourism Malaysia, Resorts World Genting and Genting SkyWorlds. It is stored in CSV format with two main columns: Question and Answer, which serve as the chatbot's knowledge base for providing tourism-related information to visitors.

## Architecture
[Dataset -> model/API -> retrieval -> user interface. Add a diagram.]

## Model
The project uses *Google Gemini 3.1 Flash-Lite* through the Gemini API to generate conversational responses. Gemini was selected because it provides natural language understanding and response generation, allowing the chatbot to answer tourism-related questions in a conversational manner. The retrieved dataset information is supplied to Gemini as additional context to help provide answers based on the project's tourism knowledge base. The chatbot can also use general knowledge to elaborate on answers when relevant information is not available in the dataset. The chatbot supports English and Bahasa Melayu and is designed to provide concise, user-friendly responses.

## How to run
[Install packages, set up .env, start the app]

## Demo
[Link to the video, and screenshots]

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
[Which tools you used, and for what]
