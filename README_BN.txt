Button Call Answer — Android Studio source project

- Volume Up এবং Volume Down-এর আলাদা ON/OFF সুইচ।
- শুধু ইনকামিং কল রিং করার সময় চালু করা Volume key কল রিসিভ করার চেষ্টা করবে।
- কল রিসিভ হয়ে গেলে key event আর intercept করা হবে না; ফলে Volume Up/Down স্বাভাবিকভাবে কলের ভলিউম বাড়াবে/কমাবে, কল কাটবে না।
- Accessibility Service এবং Phone State permission দিতে হবে।
- Android 8.0 (API 26) বা পরবর্তী ভার্সনে ANSWER_PHONE_CALLS অনুমতি দিয়ে কল রিসিভ করার চেষ্টা করে।
- Android 7-এ এই implementation কল রিসিভ করবে না; Android 8+ হলেও নির্মাতা/ROM অনুযায়ী key interception আলাদা হতে পারে।
- Power Button-এর press সাধারণ third-party app নির্ভরযোগ্যভাবে ধরতে পারে না।
- এটি APK নয়; Android Studio-তে Build > Build APK(s) দিয়ে APK তৈরি করুন।
