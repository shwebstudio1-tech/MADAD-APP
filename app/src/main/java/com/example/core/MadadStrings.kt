package com.example.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.google.firebase.Timestamp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

data class LocalizedText(
    val en: String,
    val ur: String,
    val ps: String? = null
) {
    fun get(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> en
        AppLanguage.UR -> ur
        AppLanguage.PS -> ps ?: ur
    }
}

object MadadStrings {
    val appName = LocalizedText("Trust Service", "ٹرسٹ سروس")
    val tagline = LocalizedText("Find Services • Hire Experts • Grow Together", "خدمات تلاش کریں • ماہرین بلائیں • آگے بڑھیں")
    val welcomeHeadline = LocalizedText("Your One-Stop\nService Marketplace", "آپ کی مکمل\nسروس مارکیٹ پلیس")
    val welcomeSubtitle = LocalizedText("Get trusted professionals near you.", "اپنے قریب قابلِ اعتماد ماہرین حاصل کریں۔")
    val welcomeSlide2Headline = LocalizedText("Verified Local\nService Experts", "تصدیق شدہ مقامی\nماہر کاریگر")
    val welcomeSlide2Subtitle = LocalizedText("Electricians, plumbers, painters & more near you.", "الیکٹریشن، پلمبر، پینٹر اور دیگر ماہرین آپ کے قریب۔")
    val welcomeSlide3Headline = LocalizedText("Book Fast,\nSafe & Reliable", "آسان، محفوظ\nاور فوری بکنگ")
    val welcomeSlide3Subtitle = LocalizedText("Track bookings easily with transparent pricing.", "شفاف قیمتوں کے ساتھ اپنی بکنگ آسانی سے ٹریک کریں۔")
    val heroSlide2Desc = LocalizedText("Verified local service technicians illustration", "مقامی ماہر کاریگروں کی تصویر")
    val heroSlide3Desc = LocalizedText("Fast and safe mobile service booking illustration", "محفوظ اور فوری موبائل بکنگ کی تصویر")
    val getStarted = LocalizedText("Get Started", "شروع کریں")
    val orContinueWith = LocalizedText("or continue with", "یا جاری رکھیں")

    val welcomeBack = LocalizedText("Welcome Back!", "خوش آمدید!")
    val signInToContinue = LocalizedText("Sign in to continue", "جاری رکھنے کے لیے سائن ان کریں")
    val createAccountTitle = LocalizedText("Create Account", "نیا اکاؤنٹ بنائیں")
    val signUpToContinue = LocalizedText("Sign up with your email to continue", "جاری رکھنے کے لیے ای میل سے رجسٹر کریں")
    val fullNameLabel = LocalizedText("Full Name", "پورا نام")
    val emailLabel = LocalizedText("Email Address", "ای میل ایڈریس")
    val passwordLabel = LocalizedText("Password", "پاس ورڈ")
    val showPasswordDesc = LocalizedText("Show password", "پاس ورڈ دکھائیں")
    val hidePasswordDesc = LocalizedText("Hide password", "پاس ورڈ چھپائیں")
    val forgotPassword = LocalizedText("Forgot Password?", "پاس ورڈ بھول گئے؟")
    val rememberMe = LocalizedText("Remember Me", "مجھے یاد رکھیں")
    val optionalPhoneLabel = LocalizedText("Phone Number (+923... optional)", "فون نمبر (اختیاری +923...)")
    val invalidPhoneHint = LocalizedText("Enter a valid Pakistani number (e.g. 03001234567)", "درست پاکستانی نمبر درج کریں (مثلاً 03001234567)")
    val invalidEmailError = LocalizedText("Enter a valid email address.", "درست ای میل ایڈریس درج کریں۔")
    val shortPasswordError = LocalizedText("Password must be at least 6 characters.", "پاس ورڈ کم از کم 6 حروف کا ہونا چاہیے۔")
    val weakSignupPasswordError = LocalizedText(
        "Use at least 8 characters with both letters and numbers.",
        "کم از کم 8 حروف اور اعداد دونوں ملا کر مضبوط پاس ورڈ بنائیں۔"
    )
    val enterNameError = LocalizedText("Please enter your full name.", "براہ کرم اپنا پورا نام درج کریں۔")
    val enterEmailForResetError = LocalizedText("Enter your email address above first to reset your password.", "پاس ورڈ ری سیٹ کرنے کے لیے پہلے اوپر اپنا ای میل درج کریں۔")
    val passwordResetSentPrefix = LocalizedText("Password reset link sent to ", "پاس ورڈ ری سیٹ لنک بھیج دیا گیا: ")
    val signInButton = LocalizedText("Sign In", "سائن ان کریں")
    val signUpButton = LocalizedText("Sign Up", "اکاؤنٹ بنائیں")
    val signInWithGoogle = LocalizedText("Continue with Google", "گوگل کے ساتھ جاری رکھیں")
    val continueWithGoogleInstant = LocalizedText(
        "Continue with Google",
        "Google کے ساتھ جاری رکھیں"
    )
    val roleSelectTitle = LocalizedText(
        "How would you like to continue?",
        "آپ کیسے جاری رکھنا چاہتے ہیں؟"
    )
    val roleSelectSubtitle = LocalizedText(
        "Choose your account type to get started with Trust Service.",
        "ٹرسٹ سروس شروع کرنے کے لیے اپنا اکاؤنٹ منتخب کریں۔"
    )
    val continueAsBuyerTitle = LocalizedText(
        "Continue as Service Buyer",
        "سروس خریدار کے طور پر جاری رکھیں"
    )
    val continueAsBuyerSubtitle = LocalizedText(
        "Find & book trusted local technicians near you",
        "اپنے قریب قابلِ اعتماد ہنر مند تلاش کریں اور بک کریں"
    )
    val continueAsProviderTitle = LocalizedText(
        "Continue as Service Provider",
        "سروس پرووائیڈر کے طور پر جاری رکھیں"
    )
    val continueAsProviderSubtitle = LocalizedText(
        "Register, verify your ID card & receive customer jobs",
        "رجسٹر کریں، شناختی کارڈ کی تصدیق کریں اور کام حاصل کریں"
    )
    val googleOtpStepTitle = LocalizedText(
        "Verify Your Phone (OTP)",
        "اپنے فون کی تصدیق کریں (OTP)"
    )
    val googleOtpStepSubtitle = LocalizedText(
        "Google sign-in succeeded. Please verify your mobile number with a 6-digit SMS OTP to secure your account.",
        "گوگل لاگ ان ہو گیا ہے۔ اکاؤنٹ کی حفاظت کے لیے اپنا موبائل نمبر 6 ہندسوں کے OTP سے تصدیق کریں۔"
    )
    val continueWithoutSmsFallback = LocalizedText(
        "Continue for now (Verify SMS later)",
        "ابھی جاری رکھیں (OTP بعد میں تصدیق کریں)"
    )
    val serviceBuyerBadge = LocalizedText("Service Buyer", "سروس خریدار")
    val serviceProviderBadge = LocalizedText("Service Provider", "سروس پرووائیڈر")
    val buyerLoginTitle = LocalizedText("Buyer Sign In", "خریدار لاگ ان")
    val buyerSignUpTitle = LocalizedText("Create Buyer Account", "خریدار اکاؤنٹ بنائیں")
    val buyerLoginSubtitle = LocalizedText(
        "Sign in to find & book trusted local experts.",
        "اپنے قریب قابلِ اعتماد ماہرین بک کرنے کے لیے سائن ان کریں۔"
    )
    val buyerSignUpSubtitle = LocalizedText(
        "Create your account to book services fast.",
        "آسانی سے سروس بک کرنے کے لیے نیا اکاؤنٹ بنائیں۔"
    )
    val providerPortalTitle = LocalizedText("Provider Portal", "پرووائیڈر پورٹل")
    val providerRegisterTitle = LocalizedText("Provider Verification", "پرووائیڈر تصدیق")
    val providerPortalSubtitle = LocalizedText(
        "Sign in with ID card or email to manage your jobs.",
        "اپنے کام سنبھالنے کے لیے شناختی کارڈ یا ای میل سے لاگ ان کریں۔"
    )
    val providerRegisterSubtitle = LocalizedText(
        "Complete account, CNIC & photo verification before entering.",
        "ایپ میں داخل ہونے سے پہلے اکاؤنٹ، شناختی کارڈ اور تصویر تصدیق مکمل کریں۔"
    )
    val providerTabSignIn = LocalizedText("Sign In", "لاگ ان")
    val providerTabRegister = LocalizedText("Register & Verify", "رجسٹر اور تصدیق")
    val providerStepAccount = LocalizedText("1. Account", "1. اکاؤنٹ")
    val providerStepDetails = LocalizedText("2. CNIC & Info", "2. کارڈ اور تفصیل")
    val providerStepPhotos = LocalizedText("3. ID Photo", "3. تصویر تصدیق")
    val providerStartVerificationCta = LocalizedText(
        "Create Account & Verify ID",
        "اکاؤنٹ بنائیں اور تصدیق مکمل کریں"
    )
    val providerPreparingVerification = LocalizedText(
        "Loading provider verification...",
        "پرووائیڈر تصدیق لوڈ ہو رہی ہے..."
    )
    val continueWithPhone = LocalizedText("Continue with Phone", "فون نمبر کے ساتھ جاری رکھیں")
    val phoneAuthTitle = LocalizedText("Continue with Phone", "فون نمبر سے لاگ ان")
    val phoneAuthSubtitle = LocalizedText(
        "Enter your Pakistani mobile number to receive a 6-digit SMS verification code.",
        "6 ہندسوں کا تصدیقی کوڈ حاصل کرنے کے لیے اپنا پاکستانی موبائل نمبر درج کریں۔"
    )
    val sendOtpBtn = LocalizedText("Send OTP Code", "OTP کوڈ بھیجیں")
    val enterOtpTitle = LocalizedText("Enter 6-Digit OTP", "6 ہندسوں کا OTP درج کریں")
    val otpSentToPrefix = LocalizedText("Verification code sent via SMS to ", "تصدیقی کوڈ SMS کے ذریعے بھیجا گیا: ")
    val otpCodeLabel = LocalizedText("6-Digit Verification Code", "6 ہندسوں کا تصدیقی کوڈ")
    val verifyOtpBtn = LocalizedText("Verify & Continue", "تصدیق کریں اور جاری رکھیں")
    val resendOtpBtn = LocalizedText("Resend OTP", "کوڈ دوبارہ بھیجیں")
    val resendOtpInPrefix = LocalizedText("Resend available in ", "دوبارہ بھیجنے میں وقت: ")
    val changePhoneBtn = LocalizedText("Change Phone Number", "فون نمبر تبدیل کریں")
    val invalidOtpError = LocalizedText("Enter a valid 6-digit OTP code.", "درست 6 ہندسوں کا OTP کوڈ درج کریں۔")
    val phoneAuthSecurityNote = LocalizedText(
        "Enter your active Pakistani mobile number (+92) to receive a 6-digit SMS verification code. You can also continue with Google or Email.",
        "6 ہندسوں کا تصدیقی کوڈ حاصل کرنے کے لیے اپنا پاکستانی موبائل نمبر (+92) درج کریں۔ آپ گوگل یا ای میل سے بھی جاری رکھ سکتے ہیں۔",
        "د 6 عددي کوډ لپاره خپل پاکستانی موبایل نمبر (+92) ولیکئ. تاسو د ګوګل یا ایمیل له لارې هم ننوتلی شئ."
    )
    val dontHaveAccount = LocalizedText("Don't have an account?", "اکاؤنٹ نہیں ہے؟")
    val alreadyHaveAccount = LocalizedText("Already have an account?", "پہلے سے اکاؤنٹ موجود ہے؟")
    val signUpLink = LocalizedText("Sign Up", "سائن اپ کریں")
    val signInLink = LocalizedText("Sign In", "سائن ان کریں")
    val verifyEmailTitle = LocalizedText("Verify Your Email", "اپنی ای میل کی تصدیق کریں")
    val verifyEmailSubtitle = LocalizedText(
        "Check your inbox and tap the link to activate your account.",
        "اپنا ان باکس چیک کریں اور اکاؤنٹ ایکٹیویٹ کرنے کے لیے لنک پر ٹیپ کریں۔"
    )
    val iveVerifiedContinue = LocalizedText("I've Verified — Continue", "تصدیق ہو گئی — جاری رکھیں")
    val resendVerification = LocalizedText("Resend Verification Email", "تصدیقی ای میل دوبارہ بھیجیں")
    val resendEmailInPrefix = LocalizedText("Resend Email in ", "دوبارہ بھیجنے میں وقت: ")
    val emailNotVerifiedYet = LocalizedText(
        "Your email is not verified yet. Open the link in your inbox first, or use Continue with Google.",
        "آپ کی ای میل ابھی تصدیق نہیں ہوئی۔ پہلے اپنے ان باکس میں موجود لنک کھولیں یا گوگل سے جاری رکھیں۔"
    )
    val verificationResentNote = LocalizedText(
        "Verification link sent. Check your inbox.",
        "تصدیقی لنک بھیج دیا گیا ہے۔ اپنا ان باکس چیک کریں۔"
    )
    val sendingVerificationLink = LocalizedText(
        "Sending verification link to your inbox...",
        "آپ کے ان باکس میں تصدیقی لنک بھیجا جا رہا ہے..."
    )
    val verificationSentToPrefix = LocalizedText(
        "Verification link sent to ",
        "تصدیقی لنک بھیج دیا گیا: "
    )
    val verificationInitialFailedNote = LocalizedText(
        "Account created, but the verification link could not be sent yet. Tap Resend below or use Continue with Google.",
        "اکاؤنٹ بن گیا ہے مگر تصدیقی لنک ابھی نہیں جا سکا۔ نیچے دوبارہ بھیجیں یا گوگل سے جاری رکھیں۔"
    )
    val editMistypedEmail = LocalizedText("Wrong email? Edit Email", "ای میل غلط ہے؟ ای میل درست کریں")
    val verifyWithPhoneInstead = LocalizedText("Verify with Phone (+92) Instead", "فون نمبر (+92) سے تصدیق کریں")
    val useAnotherAccount = LocalizedText("Use Another Account", "دوسرا اکاؤنٹ استعمال کریں")
    val heroIllustrationDesc = LocalizedText("Pakistan map and landmark illustration", "پاکستان کا نقشہ اور مینارِ پاکستان")

    val signOutButton = LocalizedText("Sign Out", "لاگ آؤٹ")
    val foundationReadyTitle = LocalizedText("Signed in to Trust Service", "ٹرسٹ سروس میں سائن ان مکمل")
    val foundationReadyBody = LocalizedText(
        "Your account is verified and synced across Pakistan.",
        "آپ کا اکاؤنٹ تصدیق شدہ اور سنک ہے۔"
    )
    val languageLabel = LocalizedText("Language / زبان", "زبان / Language")
    val darkModeLabel = LocalizedText("Dark Mode", "ڈارک موڈ")
    val syncStatusLabel = LocalizedText("Firestore Sync", "فائر اسٹور سنک")
    val connectedLabel = LocalizedText("Connected", "منسلک")
    val loadingLabel = LocalizedText("Loading...", "لوڈ ہو رہا ہے...")
    val backContentDesc = LocalizedText("Go back", "واپس جائیں")

    // Home / Categories / Bookings / Profile Tabs
    val navHome = LocalizedText("Home", "ہوم")
    val navCategories = LocalizedText("Categories", "کیٹیگریز")
    val navBookings = LocalizedText("Bookings", "بکنگز")
    val navProfile = LocalizedText("Profile", "پروفائل")

    val defaultCityMardan = LocalizedText("Pakistan", "پاکستان", "پاکستان")
    val allMardanAreas = LocalizedText("All Cities", "تمام شہر", "ټول ښارونه")
    val selectAreaTitle = LocalizedText("Select Your City & Area", "اپنا شہر اور علاقہ منتخب کریں", "خپل ښار او سیمه وټاکئ")
    val notificationsTitle = LocalizedText("Notifications", "اطلاعات")
    val noNotificationsYet = LocalizedText("No notifications yet.", "ابھی کوئی اطلاع نہیں ہے۔")
    val searchPlaceholder = LocalizedText("Search for any service...", "کوئی بھی سروس تلاش کریں...")
    val filterButtonDesc = LocalizedText("Filter services", "سروسز فلٹر کریں")
    val clearSearchDesc = LocalizedText("Clear search", "تلاش صاف کریں")

    val trustedPlatformBadge = LocalizedText("Trusted Platform", "قابلِ اعتماد پلیٹ فارم")
    val homeBannerHeadline = LocalizedText("Find the Best\nServices Near You", "اپنے قریب بہترین\nخدمات حاصل کریں")
    val homeBannerTagline = LocalizedText("Fast • Secure • Reliable", "تیز • محفوظ • قابلِ اعتماد")
    val exploreNow = LocalizedText("Explore Now", "ابھی دیکھیں")
    val homeTechnicianDesc = LocalizedText("Friendly local technician", "مقامی ماہر ٹیکنیشن")

    val popularCategories = LocalizedText("Popular Categories", "مقبول کیٹیگریز")
    val viewAll = LocalizedText("View All", "سب دیکھیں")
    val specialOfferBadge = LocalizedText("Direct Pricing", "شفاف قیمتیں", "روښانه بیې")
    val specialOfferTitle = LocalizedText("See Rates Before Booking", "بکنگ سے پہلے اندازاً ریٹ دیکھیں", "له بکینګ مخکې اټکل شوې بیه وګورئ")
    val specialOfferSubtitle = LocalizedText("Pay directly after the work is done", "کام مکمل ہونے پر براہِ راست ادائیگی", "د کار له بشپړیدو وروسته نغده تادیه")

    val filterTitle = LocalizedText("Filter Providers", "ماہرین فلٹر کریں")
    val filterVerifiedOnly = LocalizedText("Verified Providers Only", "صرف تصدیق شدہ ماہرین")
    val filterAvailableOnly = LocalizedText("Available Now Only", "صرف دستیاب ماہرین")
    val resetFilters = LocalizedText("Reset", "ری سیٹ")
    val applyFilters = LocalizedText("Apply", "لاگو کریں")

    val allCategoriesOption = LocalizedText("All", "سب")
    val matchingProvidersTitle = LocalizedText("Local Providers Near You", "آپ کے قریب مقامی ماہرین")
    val noProvidersInAreaTitle = LocalizedText("No providers listed here yet", "یہاں ابھی کوئی ماہر دستیاب نہیں")
    val noProvidersInAreaSubtitle = LocalizedText(
        "Providers across Pakistan are being onboarded. Try clearing filters or checking another city.",
        "پورے پاکستان سے ماہرین شامل کیے جا رہے ہیں۔ فلٹر صاف کریں یا دوسرا شہر منتخب کریں۔"
    )
    val verifiedBadgeLabel = LocalizedText("Verified", "تصدیق شدہ")
    val availableNowLabel = LocalizedText("Available", "دستیاب")
    val yearsExpSuffix = LocalizedText("yrs exp", "سال تجربہ")

    val myBookingsTitle = LocalizedText("My Bookings", "میری بکنگز")
    val noBookingsTitle = LocalizedText("No bookings yet", "ابھی کوئی بکنگ نہیں ہے")
    val noBookingsSubtitle = LocalizedText(
        "Explore local services across Pakistan to submit your first booking request.",
        "اپنی پہلی بکنگ کے لیے پاکستان بھر کی مقامی خدمات دیکھیں۔"
    )
    val browseServicesCta = LocalizedText("Browse Services", "خدمات دیکھیں")

    val profileTitle = LocalizedText("My Profile", "میرا پروفائل")
    val activeRoleLabel = LocalizedText("Active Mode", "فعال کردار")
    val roleCustomerLabel = LocalizedText("Customer", "کسٹمر")
    val roleProviderLabel = LocalizedText("Provider", "پرووائیڈر")
    val roleAdminBadge = LocalizedText("Admin Access", "ایڈمن رسائی")
    val areaSettingLabel = LocalizedText("City / Area", "شہر / علاقہ", "ښار / سیمه")

    // Become a Service Provider (Left Screen)
    val becomeProviderTitle = LocalizedText("Become a\nService Provider", "سروس پرووائیڈر\nبنیں")
    val becomeProviderSubtitle = LocalizedText(
        "Grow your business and get more customers on Trust Service",
        "ٹرسٹ سروس پر اپنا کام بڑھائیں اور مزید کسٹمرز حاصل کریں"
    )
    val businessTypeIndividual = LocalizedText("Individual", "انفرادی")
    val individualProviderBadge = LocalizedText("Individual Service Provider", "انفرادی سروس پرووائیڈر")
    val fullNamePlaceholder = LocalizedText("Enter your full name", "اپنا پورا نام درج کریں")
    val phoneNumberLabel = LocalizedText("Phone Number (e.g. 03XX-XXXXXXX)", "فون نمبر (مثلاً 03XX-XXXXXXX)")
    val providerEmailLabel = LocalizedText("Provider Email Address", "پرووائیڈر ای میل ایڈریس")
    val providerEmailPlaceholder = LocalizedText("Enter your email address", "اپنا ای میل ایڈریس درج کریں")
    val invalidProviderEmailError = LocalizedText("Please enter a valid email address.", "براہ کرم درست ای میل ایڈریس درج کریں۔")
    val selectProfessionLabel = LocalizedText("Choose your profession", "اپنا پیشہ منتخب کریں")
    val professionOtherOption = LocalizedText("Other", "دیگر")
    val customProfessionLabel = LocalizedText("Specify Your Profession", "اپنا پیشہ لکھیں")
    val customProfessionPlaceholder = LocalizedText("e.g. Tailor, Welder, Solar Installer", "مثلاً درزی، ویلڈر، سولر ٹیکنیشن")
    val enterCustomProfessionError = LocalizedText("Please specify your profession.", "براہ کرم اپنا پیشہ درج کریں۔")
    val selectCoverageLocationLabel = LocalizedText("Select coverage cities & areas", "سروس کے شہر اور علاقے منتخب کریں")
    val experienceYearsTitle = LocalizedText("Years of Experience (Optional)", "تجربہ (سالوں میں، اختیاری)")
    val experienceYearsLabel = LocalizedText("e.g. 5 (Optional)", "مثلاً 5 (اختیاری)")
    val shortBioLabel = LocalizedText("Short Bio / Skills", "مختصر تعارف / مہارت")
    val identityVerificationSectionTitle = LocalizedText("ID Card Verification & Login", "شناختی کارڈ تصدیق اور لاگ ان")
    val identityVerificationSectionSubtitle = LocalizedText(
        "Required for complete account verification and provider login.",
        "مکمل اکاؤنٹ تصدیق اور پرووائیڈر لاگ ان کے لیے لازمی ہے۔"
    )
    val cnicNumberLabel = LocalizedText("CNIC / ID Card Number (13 digits)", "شناختی کارڈ (CNIC) نمبر (13 ہندسے)")
    val cnicPlaceholder = LocalizedText("XXXXX-XXXXXXX-X", "XXXXX-XXXXXXX-X")
    val invalidCnicError = LocalizedText("Please enter a valid 13-digit CNIC / ID card number.", "براہ کرم درست 13 ہندسوں کا شناختی کارڈ نمبر درج کریں۔")
    val dobLabel = LocalizedText("Date of Birth (DOB)", "تاریخِ پیدائش")
    val dobPlaceholder = LocalizedText("Tap to select Date of Birth", "تاریخِ پیدائش منتخب کریں")
    val invalidDobError = LocalizedText("Please select your Date of Birth (must be 18+).", "براہ کرم درست تاریخِ پیدائش منتخب کریں (کم از کم 18 سال)۔")
    val providerPasswordLabel = LocalizedText("Create Provider Password", "پرووائیڈر لاگ ان پاس ورڈ بنائیں")
    val providerPasswordUpdateLabel = LocalizedText("New Password (Optional)", "نیا پاس ورڈ (اختیاری)")
    val providerConfirmPasswordLabel = LocalizedText("Confirm Password", "پاس ورڈ کی تصدیق کریں")
    val providerPasswordHelper = LocalizedText(
        "Use at least 8 characters with letters and numbers for ID card login.",
        "شناختی کارڈ لاگ ان کے لیے کم از کم 8 حروف اور اعداد استعمال کریں۔"
    )
    val passwordMismatchError = LocalizedText("Passwords do not match.", "پاس ورڈ آپس میں نہیں مل رہے۔")
    val kycIdentityRequiredError = LocalizedText(
        "Please enter your 13-digit CNIC number, Date of Birth, and upload both CNIC & Profile photos.",
        "براہ کرم 13 ہندسوں کا شناختی کارڈ نمبر، تاریخِ پیدائش اور شناختی کارڈ و پروفائل تصویر مکمل کریں۔"
    )
    val providerCnicLoginButton = LocalizedText("Provider Login (ID Card)", "پرووائیڈر لاگ ان (شناختی کارڈ)")
    val providerCnicLoginTitle = LocalizedText("Provider Login", "پرووائیڈر لاگ ان")
    val providerCnicLoginSubtitle = LocalizedText(
        "Sign in with your verified CNIC / ID Card number and password.",
        "اپنے شناختی کارڈ نمبر اور پاس ورڈ سے لاگ ان کریں۔"
    )
    val providerCnicLoginCta = LocalizedText("Login as Provider", "پرووائیڈر کے طور پر لاگ ان کریں")
    val providerCnicNotFoundError = LocalizedText(
        "No provider ID card found on this device. Register as a Service Provider first or sign in with Google/Email/Phone.",
        "اس ڈیوائس پر یہ شناختی کارڈ رجسٹرڈ نہیں ملا۔ پہلے سروس پرووائیڈر بنیں یا Google/Email/Phone سے لاگ ان کریں۔"
    )
    val providerCnicWrongPasswordError = LocalizedText(
        "Incorrect password. Please try again.",
        "پاس ورڈ غلط ہے۔ دوبارہ کوشش کریں۔"
    )
    val providerCnicLockedPrefix = LocalizedText(
        "Too many failed attempts. Please wait ",
        "بہت زیادہ غلط کوششیں۔ براہ کرم انتظار کریں "
    )
    val providerCnicVerifiedCloudPrompt = LocalizedText(
        "ID card & password verified! Complete cloud sign-in with your linked account below to open your live dashboard.",
        "شناختی کارڈ اور پاس ورڈ تصدیق ہو گئے! لائیو ڈیش بورڈ کھولنے کے لیے نیچے لنکڈ اکاؤنٹ سے سائن ان مکمل کریں۔"
    )
    val providerTermsAgreePrefix = LocalizedText("I agree to Trust Service Provider Terms & Privacy Policy", "میں ٹرسٹ سروس کی شرائط اور رازداری کی پالیسی سے متفق ہوں")
    val registerAsProviderCta = LocalizedText("Register as Provider", "پرووائیڈر بنیں")
    val saveProviderProfileCta = LocalizedText("Save & Continue", "محفوظ کریں اور جاری رکھیں")
    val professionPickerTitle = LocalizedText("Select Professions", "پیشے منتخب کریں")
    val areaPickerMultiTitle = LocalizedText("Select Service Area", "سروس کا علاقہ منتخب کریں")
    val doneButton = LocalizedText("Done", "مکمل")
    val acceptTermsError = LocalizedText("Please agree to Trust Service Provider Terms first.", "براہ کرم پہلے شرائط و ضوابط سے اتفاق کریں۔")
    val selectProfessionError = LocalizedText("Please select at least one profession.", "براہ کرم کم از کم ایک پیشہ منتخب کریں۔")
    val selectAreaError = LocalizedText("Please select a city/area.", "براہ کرم ایک علاقہ منتخب کریں۔")

    // Provider Verification / KYC (Middle Screen)
    val providerVerificationTitle = LocalizedText("Provider Verification", "پرووائیڈر تصدیق")
    val verifyYourIdentityTitle = LocalizedText("Verify Your Identity", "اپنی شناخت کی تصدیق کریں")
    val verifyYourIdentitySubtitle = LocalizedText(
        "Complete your KYC to get verified and start receiving bookings.",
        "تصدیق شدہ بیج اور بکنگز حاصل کرنے کے لیے کے وائی سی مکمل کریں۔"
    )
    val stepUploadCnicTitle = LocalizedText("Upload CNIC", "شناختی کارڈ (CNIC) اپ لوڈ کریں")
    val stepUploadCnicSubtitle = LocalizedText("Upload a clear photo of your CNIC", "اپنے شناختی کارڈ کی واضح تصویر منتخب کریں")
    val stepProfilePhotoTitle = LocalizedText("Profile Photo", "پروفائل تصویر")
    val stepProfilePhotoSubtitle = LocalizedText("Upload a professional photo", "ایک واضح اور پروفیشنل تصویر منتخب کریں")
    val stepWorkProofTitle = LocalizedText("Work Proof", "کام کا ثبوت")
    val stepWorkProofSubtitle = LocalizedText("Add proof of your work (e.g. license, certificate)", "اپنے کام کا ثبوت (لائسنس یا سرٹیفکیٹ) شامل کریں")
    val stepVerificationReviewTitle = LocalizedText("Verification Review", "تصدیقی جائزہ")
    val stepVerificationReviewSubtitle = LocalizedText("Our team will review your documents within 24 hours", "ہماری ٹیم 24 گھنٹوں میں آپ کے دستاویزات کا جائزہ لے گی")
    val submitForVerificationCta = LocalizedText("Submit for Verification", "تصدیق کے لیے جمع کروائیں")
    val continueToDashboardCta = LocalizedText("Go to Provider Dashboard", "پرووائیڈر ڈیش بورڈ پر جائیں")
    val verificationSecurityNote = LocalizedText(
        "Your information is secure and will only be used for verification.",
        "آپ کی معلومات محفوظ ہیں اور صرف تصدیق کے لیے استعمال ہوں گی۔"
    )
    val selectAllKycError = LocalizedText(
        "Please pick at least your CNIC photo and Profile photo before submitting.",
        "براہ کرم جمع کرانے سے پہلے شناختی کارڈ اور پروفائل تصویر منتخب کریں۔"
    )
    val kycHelpTitle = LocalizedText("KYC Verification Guide", "تصدیقی رہنمائی")
    val kycHelpBody = LocalizedText(
        "Upload clear photos of your valid CNIC, a recent headshot, and any trade certificate or shop card. Our team reviews submissions across Pakistan within 24 hours.",
        "واضح شناختی کارڈ، حالیہ تصویر، اور کام کا سرٹیفکیٹ یا دکان کارڈ شامل کریں۔ ایڈمن 24 گھنٹوں میں جائزہ لیتا ہے۔"
    )
    val attachedBadge = LocalizedText("Attached", "منسلک")
    val tapToPickPhoto = LocalizedText("Tap to pick photo", "تصویر منتخب کریں")

    // Verification Statuses
    val statusUnverified = LocalizedText("Unverified", "غیر تصدیق شدہ")
    val statusPendingReview = LocalizedText("Pending Review", "جائزے کے تحت")
    val statusVerified = LocalizedText("Verified", "تصدیق شدہ")
    val statusRejected = LocalizedText("Action Needed", "دوبارہ جمع کرائیں", "بیا وسپارئ")
    val kycWaitingApprovalTitle = LocalizedText(
        "Waiting for Approval",
        "منظوری کا انتظار ہے",
        "د تایید په تمه"
    )
    val kycWaitingApprovalBody = LocalizedText(
        "Your CNIC, date of birth, and documents are submitted and locked while our team reviews them. You cannot change or resubmit them until approved or rejected.",
        "آپ کا شناختی کارڈ، تاریخ پیدائش اور دستاویزات جمع ہو چکی ہیں اور جائزے کے دوران لاک ہیں۔ منظوری یا مسترد ہونے تک آپ ان میں تبدیلی نہیں کر سکتے۔",
        "ستاسو تذکره، د زیږون نیټه او اسناد سپارل شوي او د بیاکتنې پر مهال بند دي."
    )
    val kycVerifiedLockedTitle = LocalizedText(
        "Identity Verified & Locked",
        "شناخت تصدیق شدہ اور لاک ہے",
        "پیژندنه تایید او بنده ده"
    )
    val kycVerifiedLockedBody = LocalizedText(
        "Your CNIC and verification documents have been approved and permanently locked for security.",
        "آپ کا شناختی کارڈ اور دستاویزات منظور ہو کر سیکیورٹی کے لیے مستقل طور پر لاک ہیں۔",
        "ستاسو تذکره او اسناد تایید شوي او د امنیت لپاره تل بند دي."
    )
    val kycSubmittedLockedChip = LocalizedText(
        "Submitted & Locked",
        "جمع شدہ اور لاک",
        "سپارل شوي او بند"
    )
    val kycIdentityLockedNote = LocalizedText(
        "CNIC number & DOB cannot be changed after submission.",
        "جمع کرانے کے بعد شناختی کارڈ نمبر اور تاریخ پیدائش تبدیل نہیں ہو سکتے۔",
        "د سپارلو وروسته تذکره او د زیږون نیټه نشي بدلیدلی."
    )
    val kycAlreadySubmittedError = LocalizedText(
        "Your verification documents are already submitted and waiting for approval.",
        "آپ کے تصدیقی دستاویزات پہلے سے جمع ہیں اور منظوری کے منتظر ہیں۔",
        "ستاسو اسناد دمخه سپارل شوي دي."
    )
    val providerHiddenUnverifiedTitle = LocalizedText(
        "Profile Hidden — Not Verified Yet",
        "پروفائل چھپی ہوئی ہے — تصدیق باقی ہے",
        "پروفایل پټ دی — تایید شوی نه دی"
    )
    val providerHiddenUnverifiedBody = LocalizedText(
        "Customers cannot see your profile until you complete your details and our admin approves your verification request.",
        "جب تک آپ اپنی معلومات مکمل کر کے ایڈمن سے تصدیق منظور نہیں کروائیں گے، آپ کا پروفائل کسٹمرز کو نظر نہیں آئے گا۔",
        "تر څو چې ستاسو معلومات بشپړ او اډمین مو تایید نه کړي، ستاسو پروفایل پیرودونکو ته نه ښکاري."
    )
    val providerHiddenPendingTitle = LocalizedText(
        "Profile Hidden — Waiting for Admin Approval",
        "پروفائل چھپی ہوئی ہے — ایڈمن کی منظوری کا انتظار ہے",
        "پروفایل پټ دی — د اډمین د تایید په تمه"
    )
    val providerHiddenPendingBody = LocalizedText(
        "Your verification request has been submitted. Your profile and Verified badge will go live only after admin approval.",
        "آپ کی تصدیقی درخواست جمع ہو چکی ہے۔ ایڈمن کی منظوری کے بعد ہی آپ کا پروفائل اور ویریفائیڈ بیج عوام کو نظر آئے گا۔",
        "ستاسو د تایید غوښتنه سپارل شوې ده. د اډمین له تایید وروسته به ستاسو پروفایل ښکاره شي."
    )
    val providerIncompleteInfoTitle = LocalizedText(
        "Profile Incomplete — Hidden from Customers",
        "پروفائل نامکمل ہے — کسٹمرز کو نظر نہیں آ رہا",
        "پروفایل نیمګړی دی — پیرودونکو ته پټ دی"
    )
    val providerIncompleteInfoBody = LocalizedText(
        "Complete your business bio, service categories, and coverage areas so your profile can appear publicly once verified.",
        "اپنا تعارف (Bio)، کیٹیگری اور علاقے مکمل کریں تاکہ تصدیق کے بعد آپ کا پروفائل کسٹمرز کو دکھ سکے۔",
        "خپل تعارف، کټګورۍ او سیمې بشپړې کړئ."
    )
    val providerHiddenStatusLine = LocalizedText(
        "Hidden from customers until info is complete & admin approves",
        "معلومات مکمل ہونے اور ایڈمن منظوری تک کسٹمرز سے چھپا ہوا",
        "تر بشپړیدو او د اډمین تر تایید پورې پټ"
    )
    val completeProfileCta = LocalizedText("Complete Profile", "پروفائل مکمل کریں", "پروفایل بشپړ کړئ")
    val requestVerificationCta = LocalizedText("Request Verification", "تصدیق کی درخواست دیں", "د تایید غوښتنه")
    val viewStatusCta = LocalizedText("View Status", "سٹیٹس دیکھیں", "حالت وګورئ")

    // Provider Dashboard, Services & Bookings (Right Screen)
    val navDashboard = LocalizedText("Dashboard", "ڈیش بورڈ")
    val navServices = LocalizedText("Services", "خدمات")
    val switchToCustomerLabel = LocalizedText("Customer View", "کسٹمر موڈ")
    val totalBookingsLabel = LocalizedText("Total Bookings", "کل بکنگز")
    val ratingStatLabel = LocalizedText("Rating", "ریٹنگ")
    val earningsStatLabel = LocalizedText("Earnings", "آمدنی")
    val getMoreBookingsTitle = LocalizedText("Get More Bookings", "مزید بکنگز حاصل کریں")
    val keepProfileActiveSubtitle = LocalizedText("Keep your profile active!", "اپنی پروفائل فعال رکھیں!")
    val availabilityOnline = LocalizedText("Available", "دستیاب")
    val availabilityOffline = LocalizedText("Offline", "آف لائن")
    val quickActionsTitle = LocalizedText("Quick Actions", "فوری اختیارات")
    val actionMyBookings = LocalizedText("My Bookings", "میری بکنگز")
    val actionAddService = LocalizedText("Add Service", "سروس شامل کریں")
    val actionVerifyKyc = LocalizedText("Verify KYC", "تصدیق (KYC)")
    val actionEditProfile = LocalizedText("Edit Profile", "پروفائل ترمیم")
    val recentBookingsTitle = LocalizedText("Recent Bookings", "حالیہ بکنگز")
    val noProviderBookingsTitle = LocalizedText("No booking requests yet", "ابھی کوئی بکنگ درخواست نہیں")
    val noProviderBookingsSubtitle = LocalizedText(
        "Once customers book your services in your city, requests will appear here.",
        "جب کسٹمرز آپ کے شہر میں سروس بک کریں گے تو یہاں نظر آئیں گی۔"
    )
    val acceptBookingBtn = LocalizedText("Accept", "قبول کریں")
    val declineBookingBtn = LocalizedText("Decline", "مسترد کریں")
    val proposeTimeBtn = LocalizedText("Propose Time", "وقت تجویز کریں")
    val startJobBtn = LocalizedText("Start Job", "کام شروع کریں")
    val completeJobBtn = LocalizedText("Mark Done", "مکمل کریں")
    val proposeTimeTitle = LocalizedText("Propose New Time", "نیا وقت تجویز کریں")
    val proposedTimeHint = LocalizedText("e.g. Tomorrow • 3:00 PM", "مثلاً کل • سہ پہر 3:00 بجے")
    val sendProposalBtn = LocalizedText("Send Time", "وقت بھیجیں")

    // Provider Services Tab
    val myServicesTitle = LocalizedText("My Services", "میری خدمات")
    val addServiceTitle = LocalizedText("Add Service", "نئی سروس شامل کریں")
    val editServiceTitle = LocalizedText("Edit Service", "سروس میں ترمیم")
    val serviceTitleHint = LocalizedText("Service Title (e.g. Pipe Leak Repair)", "سروس کا نام (مثلاً پائپ لیک مرمت)")
    val serviceDescHint = LocalizedText("Short description of what is included", "کام کی مختصر تفصیل")
    val serviceMinPriceHint = LocalizedText("Starting Price (PKR)", "کم از کم قیمت (روپے)")
    val serviceMaxPriceHint = LocalizedText("Max Price (PKR)", "زیادہ سے زیادہ قیمت (روپے)")
    val saveServiceBtn = LocalizedText("Save Service", "سروس محفوظ کریں")
    val deleteServiceDesc = LocalizedText("Delete service", "سروس حذف کریں")
    val noServicesYetTitle = LocalizedText("No services added yet", "ابھی کوئی سروس شامل نہیں")
    val noServicesYetSubtitle = LocalizedText(
        "Add transparent PKR pricing so customers across Pakistan can book you easily.",
        "کسٹمرز کے لیے شفاف قیمتوں کے ساتھ سروس شامل کریں۔"
    )
    val providerOnboardingCardTitle = LocalizedText("Earn with Trust Service", "ٹرسٹ سروس کے ساتھ کمائیں")
    val providerOnboardingCardSubtitle = LocalizedText(
        "Switch your account to a verified Pakistan service provider.",
        "اپنے اکاؤنٹ کو تصدیق شدہ سروس پرووائیڈر میں تبدیل کریں۔"
    )
    val providerDashboardTitle = LocalizedText("Provider Dashboard", "پرووائیڈر ڈیش بورڈ")
    val providerDashboardSubtitle = LocalizedText(
        "Manage jobs, services, schedule & wallet earnings.",
        "کام، سروسز، اوقات اور والیٹ آمدنی منظم کریں۔"
    )
    val joinNowCta = LocalizedText("Join Now", "شامل ہوں")
    val openDashboardCta = LocalizedText("Open", "کھولیں")
    val providerModeBadge = LocalizedText("PROVIDER MODE", "پرووائیڈر موڈ")

    // Provider Wallet Screen (Left Screen)
    val navWallet = LocalizedText("Wallet", "والیٹ")
    val actionWallet = LocalizedText("Wallet", "والیٹ")
    val availableBalanceLabel = LocalizedText("Available Balance", "دستیاب بیلنس")
    val withdrawBtn = LocalizedText("Withdraw", "رقم نکالیں")
    val totalEarningsLabel = LocalizedText("Total Earnings", "کل آمدنی")
    val thisMonthLabel = LocalizedText("This Month", "اس ماہ")
    val allTimeLabel = LocalizedText("All Time", "مکمل")
    val earningsAnalyticsTitle = LocalizedText("Earnings Analytics", "آمدنی کا تجزیہ")
    val recentTransactionsTitle = LocalizedText("Recent Transactions", "حالیہ لین دین")
    val allTransactionsTitle = LocalizedText("All Transactions", "تمام لین دین")
    val bookingEarningLabel = LocalizedText("Booking Earning", "بکنگ کی آمدنی")
    val withdrawalDebitLabel = LocalizedText("Withdrawal", "رقم نکلوائی")
    val noTransactionsYet = LocalizedText("No completed earnings or withdrawals yet.", "ابھی کوئی مکمل آمدنی یا لین دین موجود نہیں۔")
    val noChartDataNote = LocalizedText("Complete bookings to see weekly earnings.", "ہفتہ وار آمدنی دیکھنے کے لیے بکنگز مکمل کریں۔")

    // Withdrawal Request Screen (Middle Screen)
    val withdrawalRequestTitle = LocalizedText("Withdrawal Request", "رقم نکلوانے کی درخواست")
    val withdrawAmountTitle = LocalizedText("Withdraw Amount", "رقم درج کریں")
    val enterAmountMinHint = LocalizedText("Enter amount (Min. PKR 500)", "رقم درج کریں (کم از کم 500 روپے)")
    val payoutMethodLabel = LocalizedText("Payout Method", "ادائیگی کا طریقہ")
    val methodJazzCash = LocalizedText("JazzCash", "جاز کیش")
    val methodEasyPaisa = LocalizedText("EasyPaisa", "ایزی پیسہ")
    val methodBankTransfer = LocalizedText("Direct Payment", "براہِ راست ادائیگی", "مخامخ تادیه")
    val payoutAccountLabel = LocalizedText("JazzCash / EasyPaisa Number", "جاز کیش / ایزی پیسہ نمبر")
    val payoutAccountHint = LocalizedText("e.g. 0300 1234567", "مثلاً 0300 1234567")
    val withdrawalFeeLabel = LocalizedText("Platform commission (already deducted on release):", "پلیٹ فارم کمیشن (ریلیز پر کٹوتی ہو چکی):")
    val youWillReceiveLabel = LocalizedText("You will receive:", "آپ کو ملے گی:")
    val requestWithdrawalCta = LocalizedText("Request Withdrawal", "رقم نکلوانے کی درخواست")
    val orDividerLabel = LocalizedText("OR", "یا")
    val instantPayoutsTitle = LocalizedText("Escrow Wallet Balance", "ایسکرو والیٹ بیلنس", "اسکرو والټ بیلنس")
    val instantPayoutsSubtitle = LocalizedText(
        "Buyer-confirmed JazzCash earnings (after 10% commission) ready to withdraw.",
        "خریدار کی تصدیق شدہ جاز کیش آمدنی (10% کمیشن کے بعد) نکلوانے کے لیے دستیاب ہے۔",
        "د پیرودونکي تایید شوې ګټه (د 10% کمیشن وروسته) د ایستلو لپاره چمتو ده."
    )
    val transactionsSecureNote = LocalizedText(
        "Your balance is verified on the server. You cannot withdraw more than your available balance.",
        "آپ کا بیلنس سرور پر چیک ہوتا ہے — دستیاب بیلنس سے زیادہ رقم نہیں نکلوائی جا سکتی۔",
        "ستاسو بیلنس په سرور کې کتل کیږي."
    )
    val withdrawalHelpTitle = LocalizedText("How Escrow & Withdrawals Work", "ایسکرو اور ادائیگی کا طریقہ", "د اسکرو او تادیې طریقه")
    val withdrawalHelpBody = LocalizedText(
        "When a buyer pays via JazzCash inside the app, funds go securely to the merchant escrow account. After you complete the job and the buyer confirms, 90% is credited to your available balance (10% platform commission). Withdraw anytime via JazzCash or EasyPaisa (Min. Rs. 500).",
        "جب خریدار ایپ کے اندر جاز کیش سے ادائیگی کرتا ہے تو رقم محفوظ مرچنٹ ایسکرو اکاؤنٹ میں ہولڈ رہتی ہے۔ کام مکمل ہونے اور خریدار کی تصدیق کے بعد 90% رقم آپ کے دستیاب بیلنس میں شامل ہوتی ہے (10% پلیٹ فارم کمیشن)۔ کم از کم 500 روپے جاز کیش یا ایزی پیسہ پر نکالیں۔",
        "کله چې پیرودونکی په اپلیکیشن کې د جاز کیش له لارې تادیه وکړي، پیسې په خوندي مرچنټ اسکرو کې ساتل کیږي. د کار له بشپړیدو وروسته 90% ستاسو بیلنس ته اضافه کیږي."
    )
    val minWithdrawalError = LocalizedText("Minimum withdrawal amount is PKR 500.", "کم از کم رقم نکلوانے کی حد 500 روپے ہے۔", "لږ تر لږه 500 روپۍ.")
    val insufficientBalanceError = LocalizedText("Insufficient available balance on server.", "سرور پر دستیاب بیلنس ناکافی ہے۔", "موجوده بیلنس بسنه نه کوي.")
    val invalidPayoutAccountError = LocalizedText("Enter a valid Pakistan mobile number (03XXXXXXXXX) and holder name.", "درست پاکستانی موبائل نمبر (03XXXXXXXXX) اور نام درج کریں۔", "سمه شمېره او نوم ولیکئ.")
    val withdrawalSubmittedToast = LocalizedText("Withdrawal request submitted for admin payout!", "رقم نکلوانے کی درخواست ایڈمن کو بھیج دی گئی!", "د پیسو ایستلو غوښتنه واستول شوه!")

    // JazzCash Merchant Escrow strings (NO personal phone numbers exposed)
    val escrowBadgeTitle = LocalizedText("JazzCash Merchant Escrow", "جاز کیش مرچنٹ ایسکرو", "د جاز کیش مرچنټ اسکرو")
    val payJazzCashEscrowTitle = LocalizedText("JazzCash (In-App Merchant)", "جاز کیش (ایپ کے اندر ادائیگی)", "جاز کیش (په اپلیکیشن کې تادیه)")
    val payJazzCashEscrowSubtitle = LocalizedText("Pay securely in-app • Held until you confirm work", "ایپ کے اندر محفوظ ادائیگی • کام کی تصدیق تک ہولڈ", "په اپلیکیشن کې خوندي تادیه")
    val merchantCheckoutTitle = LocalizedText("JazzCash Secure Checkout", "جاز کیش محفوظ چیک آؤٹ", "د جاز کیش خوندي تادیه")
    val merchantCheckoutNote = LocalizedText(
        "You will pay directly through the official JazzCash Merchant gateway inside the app. Funds stay safely held in escrow until the provider completes the work and you confirm.",
        "آپ ایپ کے اندر آفیشل جاز کیش مرچنٹ گیٹ وے سے براہِ راست ادائیگی کریں گے۔ رقم اس وقت تک محفوظ ہولڈ رہے گی جب تک کام مکمل ہونے کی تصدیق نہ کر دیں۔",
        "تاسو به د رسمي جاز کیش مرچنټ ګیټ وے له لارې خوندي تادیه کوئ."
    )
    val merchantNotConfiguredTitle = LocalizedText("Merchant Gateway Setup Pending", "مرچنٹ گیٹ وے ابھی فعال ہو رہا ہے", "مرچنټ ګیټ وے ترتیب ته اړتیا لري")
    val merchantNotConfiguredBody = LocalizedText(
        "JazzCash merchant checkout is connected to our secure backend and waiting for live Merchant ID, Password, and Integrity Salt to be configured in Firebase Secret Manager. You can still choose Cash on Visit for now.",
        "جاز کیش مرچنٹ چیک آؤٹ محفوظ بیک اینڈ کے ساتھ تیار ہے اور لائیو مرچنٹ کریڈنشلز (Merchant ID، Password، Integrity Salt) کا انتظار ہے۔ فی الحال آپ وزٹ پر نقد ادائیگی منتخب کر سکتے ہیں۔",
        "جاز کیش مرچنټ ګیټ وے اوس مهال د ترتیب په تمه دی. تاسو اوس د لیدنې پر مهال نغده تادیه غوره کولی شئ."
    )
    val escrowAmountLabel = LocalizedText("Escrow Amount (PKR)", "ایسکرو رقم (روپے)", "د اسکرو اندازه")
    val escrowAmountHint = LocalizedText("Enter agreed PKR booking amount", "طے شدہ رقم درج کریں", "اندازه ولیکئ")
    val escrowAmountRequiredError = LocalizedText("Please enter a valid payment amount greater than PKR 0.", "براہِ کرم 0 سے زیادہ درست رقم درج کریں۔", "مهرباني وکړئ سمه اندازه ولیکئ.")
    val escrowHowItWorksNote = LocalizedText(
        "Pay inside the app via official JazzCash Merchant checkout (Wallet or Card). Held safely until you confirm job completion — 10% platform commission applies on release.",
        "ایپ کے اندر آفیشل جاز کیش مرچنٹ چیک آؤٹ سے ادائیگی کریں۔ کام کی تصدیق تک رقم محفوظ رہتی ہے اور ریلیز پر 10% پلیٹ فارم کمیشن لاگو ہوتا ہے۔",
        "د جاز کیش مرچنټ له لارې په اپلیکیشن کې تادیه وکړئ."
    )
    val confirmWorkReleaseBtn = LocalizedText("Confirm Work & Release Payment", "کام کی تصدیق اور ادائیگی ریلیز کریں", "کار تایید او پیسې خوشې کړئ")
    val confirmWorkReleaseTitle = LocalizedText("Release Escrow Payment?", "ایسکرو ادائیگی ریلیز کریں؟", "پیسې خوشې کړئ؟")
    val confirmWorkReleaseBody = LocalizedText(
        "Confirm that the work is completed satisfactorily. The held payment will be added to the provider's wallet minus 10% platform commission.",
        "تصدیق کریں کہ کام تسلی بخش طور پر مکمل ہو گیا ہے۔ ہولڈ رقم 10% کمیشن کاٹ کر پرووائیڈر کے والیٹ میں منتقل کر دی جائے گی۔",
        "تایید کړئ چې کار بشپړ شوی دی."
    )
    val escrowReleasedToast = LocalizedText("Payment released to provider wallet!", "ادائیگی پرووائیڈر کے والیٹ میں ریلیز ہو گئی!", "پیسې خوشې شوې!")
    val escrowInitiatedLabel = LocalizedText("Awaiting Checkout Completion", "چیک آؤٹ ادائیگی زیرِ التواء", "د تادیې په تمه")
    val escrowHeldLabel = LocalizedText("Held Safely in Escrow", "ایسکرو میں محفوظ ہولڈ", "په اسکرو کې خوندي")
    val escrowReleasedLabel = LocalizedText("Released to Provider Wallet", "پرووائیڈر والیٹ میں ریلیز", "خوشې شوې")
    val escrowFailedLabel = LocalizedText("Payment Failed / Cancelled", "ادائیگی ناکام / منسوخ", "تادیه ناکامه شوه")
    val escrowRefundedLabel = LocalizedText("Refunded to Buyer", "خریدار کو واپس", "بېرته ورکړل شوې")
    val heldInEscrowLabel = LocalizedText("Held in Escrow", "ایسکرو میں ہولڈ", "په اسکرو کې")
    val pendingWithdrawalLabel = LocalizedText("Pending Payout", "زیرِ التواء ادائیگی", "پاتې تادیه")
    val totalWithdrawnLabel = LocalizedText("Total Withdrawn", "کل نکلوائی گئی رقم", "ټولې ایستل شوې")
    val commissionInfoLabel = LocalizedText("Commission (10%)", "کمیشن (10%)", "کمیشن (10%)")
    val holderNameLabel = LocalizedText("Account Holder Name", "اکاؤنٹ ہولڈر کا نام", "د حساب لرونکي نوم")
    val holderNameHint = LocalizedText("e.g. Muhammad Ali", "مثلاً محمد علی", "مثلاً محمد علي")
    val walletNoBalanceHint = LocalizedText("Available balance is below Rs. 500 minimum withdrawal.", "دستیاب بیلنس کم از کم 500 روپے کی حد سے کم ہے۔", "بیلنس د 500 څخه کم دی.")

    // Booking Management Screen (Right Screen)
    val bookingManagementTitle = LocalizedText("Booking Management", "بکنگ مینجمنٹ")
    val statusFilterPending = LocalizedText("Pending", "زیرِ التواء")
    val statusFilterInProgress = LocalizedText("In Progress", "جاری")
    val statusFilterCompleted = LocalizedText("Completed", "مکمل")
    val statusDeclinedLabel = LocalizedText("Declined", "مسترد")
    val statusAcceptedLabel = LocalizedText("Accepted", "قبول شدہ")
    val statusTimeProposedLabel = LocalizedText("Time Proposed", "وقت تجویز")
    val viewDetailsBtn = LocalizedText("View Details", "تفصیل دیکھیں")
    val acceptRequestBtn = LocalizedText("Accept Request", "درخواست قبول کریں")
    val updateStatusBtn = LocalizedText("Update Status", "اسٹیٹس اپڈیٹ")
    val viewReviewBtn = LocalizedText("View Review", "ریویو دیکھیں")
    val bookingDetailsTitle = LocalizedText("Booking Details", "بکنگ کی تفصیلات")
    val customerLabel = LocalizedText("Customer", "کسٹمر")
    val customerPhoneLabel = LocalizedText("Customer Phone", "کسٹمر فون")
    val areaLocationLabel = LocalizedText("Location", "علاقہ")
    val scheduledTimeLabel = LocalizedText("Scheduled", "مقررہ وقت")
    val estimatedAmountLabel = LocalizedText("Estimated Price", "تخمینی قیمت")
    val issueDescriptionLabel = LocalizedText("Issue Details", "کام کی تفصیل")
    val updateBookingStatusTitle = LocalizedText("Update Booking Status", "بکنگ اسٹیٹس تبدیل کریں")
    val filterBookingsTitle = LocalizedText("Filter Bookings", "بکنگز فلٹر کریں")
    val allAreasFilterLabel = LocalizedText("All Cities", "تمام شہر")
    val reviewDialogTitle = LocalizedText("Customer Feedback", "کسٹمر کا ریویو")
    val reviewPendingNote = LocalizedText(
        "Job completed! Customer rating will appear here once submitted.",
        "کام مکمل ہو گیا ہے! کسٹمر کی جانب سے ریویو جمع ہوتے ہی یہاں نظر آئے گا۔"
    )
    val closeBtn = LocalizedText("Close", "بند کریں")

    // Customer Booking Flow (#7 - #10)
    val topRatedProvidersTitle = LocalizedText("Top Rated Service Providers", "اعلیٰ درجہ بند ماہرین")
    val shareProviderLabel = LocalizedText("Share", "شیئر کریں")
    val trustVerifiedLabel = LocalizedText("Verified", "تصدیق شدہ")
    val trustFastServiceLabel = LocalizedText("Fast Service", "تیز سروس")
    val trustTopRatedLabel = LocalizedText("Top Rated", "اعلیٰ درجہ")
    val serviceDetailsTitle = LocalizedText("Service Details", "سروس کی تفصیلات")
    val selectServiceLabel = LocalizedText("Select Service", "سروس منتخب کریں")
    val standardVisitTitle = LocalizedText("Standard Service Visit", "معمول کا سروس وزٹ")
    val perVisitSuffix = LocalizedText("/ visit", "/ وزٹ")
    val describeIssueLabel = LocalizedText("Describe Problem / Work Needed", "مسئلہ یا کام کی تفصیل لکھیں")
    val describeIssueHint = LocalizedText("e.g. Kitchen sink tap leaking continuously", "مثلاً کچن کے نل سے پانی ٹپک رہا ہے")
    val selectDateAndTimeLabel = LocalizedText("Select Date & Time", "تاریخ اور وقت منتخب کریں")
    val bookNowCta = LocalizedText("Book Now", "ابھی بک کریں")
    val messageProviderCta = LocalizedText("Call Provider", "ماہر کو کال کریں")
    val issueRequiredError = LocalizedText("Please describe your issue (at least 3 characters).", "براہ کرم کم از کم 3 حروف میں مسئلہ بیان کریں۔")
    val cannotBookSelfError = LocalizedText("You cannot book your own provider profile.", "آپ اپنی ہی پرووائیڈر پروفائل بک نہیں کر سکتے۔")
    val availableTodayPrefix = LocalizedText("Available", "دستیاب")

    val bookingConfirmationTitle = LocalizedText("Booking Confirmation", "بکنگ کی تصدیق")
    val editLabel = LocalizedText("Edit", "تبدیل کریں")
    val addressNotesLabel = LocalizedText("House / Street Landmark (Optional)", "گھر / گلی کا پتہ (اختیاری)")
    val addressNotesHint = LocalizedText("e.g. Street 4, House 12 near Masjid", "مثلاً گلی نمبر 4، مکان 12 مسجد کے قریب")
    val serviceFeeLabel = LocalizedText("Service Fee", "سروس فیس")
    val platformFeeLabel = LocalizedText("Platform Fee", "پلیٹ فارم فیس")
    val promoDiscountLabel = LocalizedText("Promo Discount", "پرومو رعایت")
    val freeLabel = LocalizedText("Free", "مفت")
    val totalAmountLabel = LocalizedText("Total Amount", "کل رقم")
    val confirmBookingCta = LocalizedText("Confirm Booking", "بکنگ کنفرم کریں")
    val infoSafeFooter = LocalizedText("Your information is safe with us", "آپ کی معلومات ہمارے پاس محفوظ ہیں")
    val bookingPolicyTitle = LocalizedText("Trust Service Booking Policy", "ٹرسٹ سروس بکنگ پالیسی")
    val bookingPolicyBody = LocalizedText(
        "Your street landmark is shared only with the provider you select. You can cancel or reschedule before the work begins.",
        "آپ کا مکمل پتہ صرف منتخب کردہ ماہر کے ساتھ شیئر کیا جاتا ہے۔ کام شروع ہونے سے پہلے آپ بکنگ منسوخ یا وقت تبدیل کر سکتے ہیں۔"
    )

    val paymentMethodTitle = LocalizedText("Payment Method", "ادائیگی کا طریقہ")
    val securePaymentsTitle = LocalizedText("Secure & Encrypted Payments", "محفوظ اور شفاف ادائیگی")
    val securePaymentsSubtitle = LocalizedText("In-App JazzCash Merchant Escrow or Cash on Visit", "ایپ کے اندر جاز کیش مرچنٹ ایسکرو یا وزٹ پر نقد ادائیگی")
    val payCardTitle = LocalizedText("Credit / Debit Card", "کریڈٹ / ڈیبٹ کارڈ")
    val payCardSubtitle = LocalizedText("On-visit POS or agreed card transfer", "موزوں کارڈ یا وزٹ پر ادائیگی")
    val payJazzCashSubtitle = LocalizedText("Secure in-app JazzCash merchant checkout", "ایپ کے اندر محفوظ جاز کیش مرچنٹ چیک آؤٹ")
    val payEasyPaisaSubtitle = LocalizedText("Direct EasyPaisa transfer on visit", "وزٹ پر براہِ راست ایزی پیسہ ادائیگی")
    val payBankSubtitle = LocalizedText("Direct bank transfer / IBFT", "براہِ راست بینک ٹرانسفر")
    val payCodTitle = LocalizedText("Cash on Visit", "وزٹ پر نقد ادائیگی")
    val payCodSubtitle = LocalizedText("Pay directly after service is completed", "کام مکمل ہونے کے بعد براہِ راست نقد ادائیگی")
    val promoCodeHint = LocalizedText("Enter Promo Code", "پرومو کوڈ درج کریں")
    val applyPromoBtn = LocalizedText("Apply", "لاگو کریں")
    val promoAppliedMsg = LocalizedText("Promo applied! Discount added.", "پرومو کوڈ لاگو ہو گیا! رعایت شامل کر دی گئی۔")
    val promoInvalidMsg = LocalizedText("Invalid promo code. Please check and try again.", "غلط پرومو کوڈ ہے۔ براہِ کرم دوبارہ چیک کریں۔")
    val proceedToPayCta = LocalizedText("Proceed to Pay", "بکنگ مکمل کریں")

    val bookingSuccessTitle = LocalizedText("Booking Successful!", "بکنگ کامیاب ہو گئی!")
    val bookingSuccessSubtitle = LocalizedText(
        "Your service has been booked successfully.",
        "آپ کی سروس کامیابی سے بک کر دی گئی ہے۔"
    )
    val bookingIdLabel = LocalizedText("Booking ID", "بکنگ آئی ڈی")
    val copiedBookingIdToast = LocalizedText("Booking ID copied", "بکنگ آئی ڈی کاپی ہو گئی")
    val serviceProviderLabel = LocalizedText("Service Provider", "سروس پرووائیڈر")
    val stepBookingConfirmed = LocalizedText("Booking Confirmed", "بکنگ کنفرم ہو گئی")
    val stepServiceInProgress = LocalizedText("Service In Progress", "سروس جاری / آئندہ مرحلہ")
    val stepWeWillNotify = LocalizedText("We'll notify you shortly", "ہم آپ کو جلد مطلع کریں گے")
    val stepCompleted = LocalizedText("Completed", "مکمل")
    val goToMyBookingsCta = LocalizedText("Go to My Bookings", "میری بکنگز پر جائیں")
    val backToHomeCta = LocalizedText("Back to Home", "ہوم پر واپس جائیں")
    val quickIssueLeak = LocalizedText("Water leak / fitting", "پانی کا رساؤ / فٹنگ")
    val quickIssueWiring = LocalizedText("Wiring / fault check", "وائرنگ / خرابی چیک")
    val quickIssueService = LocalizedText("Full inspection & service", "مکمل معائنہ اور سروس")

    // Location Selection Screen (#5)
    val selectYourLocationTitle = LocalizedText("Select Your City & Location", "اپنا شہر اور علاقہ منتخب کریں")
    val selectYourLocationSubtitle = LocalizedText("Find trusted services in major cities across Pakistan", "پاکستان کے تمام بڑے شہروں میں بہترین خدمات تلاش کریں")
    val currentLocationLabel = LocalizedText("Current Location", "موجودہ مقام")
    val searchAreaPlaceholder = LocalizedText("Search city or area (e.g. Lahore, Pindi, DHA)...", "شہر یا علاقہ تلاش کریں (مثلاً لاہور، پشاور، کراچی)...")
    val popularAreasTitle = LocalizedText("Major Cities & Areas", "بڑے شہر اور مشہور علاقے")
    val confirmLocationCta = LocalizedText("Confirm Location", "مقام کی تصدیق کریں")
    val locationUpdatedToast = LocalizedText("City & area updated", "شہر اور علاقہ اپڈیٹ ہو گیا")

    // My Bookings & Booking Tracking (#11 & #12)
    val manageBookingsSubtitle = LocalizedText("Manage your bookings and track status", "اپنی بکنگز دیکھیں اور لائیو اسٹیٹس ٹریک کریں")
    val filterUpcoming = LocalizedText("Upcoming", "آئندہ")
    val filterCompleted = LocalizedText("Completed", "مکمل")
    val filterCancelled = LocalizedText("Cancelled", "منسوخ")
    val trackOrderBtn = LocalizedText("Track Order", "ٹریک آرڈر")
    val bookingTrackingTitle = LocalizedText("Booking Tracking", "بکنگ ٹریکنگ")
    val copyBookingIdDesc = LocalizedText("Copy booking ID", "بکنگ آئی ڈی کاپی کریں")
    val statusRequestedLabel = LocalizedText("Requested", "درخواست بھیجی گئی")
    val statusInProgressLabel = LocalizedText("In Progress", "جاری ہے")
    val statusCancelledLabel = LocalizedText("Cancelled", "منسوخ")
    val statusDisputedLabel = LocalizedText("Disputed", "تنازعہ")
    val timelineConfirmedTitle = LocalizedText("Request Sent", "درخواست بھیج دی گئی", "غوښتنه واستول شوه")
    val timelineConfirmedSubtitle = LocalizedText("Waiting for the provider to accept your request", "ماہر کی منظوری کا انتظار ہے", "د کاریګر منلو ته انتظار")
    val timelineOnTheWayTitle = LocalizedText("Provider Accepted", "ماہر نے درخواست قبول کر لی", "کاریګر غوښتنه ومنله")
    val timelineOnTheWayEta = LocalizedText("Coordinate arrival time via call, WhatsApp, or chat", "کال، واٹس ایپ یا چیٹ پر آمد کا وقت طے کریں", "د تلیفون یا چټ له لارې وخت وټاکئ")
    val timelineLiveBadge = LocalizedText("Accepted", "منظور", "منل شوی")
    val timelineDistanceLabel = LocalizedText("Contact provider", "ماہر سے رابطہ کریں", "کاریګر سره اړیکه")
    val timelineInProgressTitle = LocalizedText("Service In Progress", "کام جاری ہے")
    val timelineCompletedTitle = LocalizedText("Booking Completed", "بکنگ مکمل ہو گئی")
    val timelineCompletedSubtitle = LocalizedText("We hope you liked our service!", "امید ہے آپ کو ہماری سروس پسند آئی!")
    val callProviderCta = LocalizedText("Call Provider", "ماہر کو کال کریں")
    val chatNowCta = LocalizedText("Chat Now", "ابھی چیٹ کریں")
    val chatBtnShort = LocalizedText("Chat", "چیٹ")
    val cancelBookingBtn = LocalizedText("Cancel Booking", "بکنگ منسوخ کریں")
    val acceptProposedTimeBtn = LocalizedText("Accept Proposed Time", "تجویز کردہ وقت قبول کریں")
    val rateAndReviewBtn = LocalizedText("Rate & Review", "ریٹنگ اور ریویو دیں")
    val submitReviewTitle = LocalizedText("Rate Your Experience", "اپنا تجربہ بیان کریں")
    val reviewCommentHint = LocalizedText("Share feedback on punctuality & quality...", "وقت کی پابندی اور کام کے معیار پر رائے دیں...")
    val submitReviewBtn = LocalizedText("Submit Review", "ریویو جمع کروائیں")
    val reviewSubmittedToast = LocalizedText("Thank you! Review submitted.", "شکریہ! آپ کا ریویو محفوظ ہو گیا۔")
    val phoneUnavailableToast = LocalizedText("Provider phone number is not listed yet — use Chat Now.", "ماہر کا فون نمبر دستیاب نہیں — براہِ کرم چیٹ استعمال کریں۔")

    // Live Chat Screen (#13)
    val onlineLabel = LocalizedText("Online", "آن لائن")
    val callUserDesc = LocalizedText("Call", "کال کریں")
    val typeMessagePlaceholder = LocalizedText("Type a message...", "پیغام لکھیں...")
    val sendMessageDesc = LocalizedText("Send message", "پیغام بھیجیں")
    val shareLocationChip = LocalizedText("Share Location", "مقام شیئر کریں")
    val sharedLocationTitle = LocalizedText("Shared Location", "شیئر کردہ مقام")
    val viewOnMapBtn = LocalizedText("View on Map", "نقشے پر دیکھیں")
    val noMessagesYetNote = LocalizedText("Send a message to coordinate arrival time and landmark.", "آمد کا وقت اور گلی کا پتہ طے کرنے کے لیے پیغام بھیجیں۔")

    // Profile & Edit Profile (#14 & #14b)
    val editProfileTitle = LocalizedText("Edit Profile", "پروفائل میں ترمیم")
    val saveChangesBtn = LocalizedText("Save Changes", "تبدیلیاں محفوظ کریں")
    val changePhotoBtn = LocalizedText("Change Photo", "تصویر تبدیل کریں")
    val professionReadOnlyLabel = LocalizedText("Profession", "پیشہ")
    val providerBioLabel = LocalizedText("Provider Bio", "ماہر کا تعارف")
    val profileSavedToast = LocalizedText("Profile updated successfully", "پروفائل کامیابی سے اپڈیٹ ہو گئی")
    val bookingsCountLabel = LocalizedText("Bookings", "بکنگز")
    val completedShortLabel = LocalizedText("Completed", "مکمل")
    val walletLabel = LocalizedText("Wallet", "والیٹ")
    val phoneDisplayLabel = LocalizedText("Phone Number", "فون نمبر")

    // Notifications Center (#15)
    val clearAllBtn = LocalizedText("Clear All", "سب صاف کریں")
    val notifFilterAll = LocalizedText("All", "سب")
    val notifFilterBookings = LocalizedText("Booking Updates", "بکنگ اپڈیٹس")
    val notifFilterOffers = LocalizedText("Offers & System", "آفرز اور سسٹم")
    val notificationsCaughtUpTitle = LocalizedText("You're all caught up!", "آپ تمام اطلاعات دیکھ چکے ہیں!")
    val notificationsCaughtUpSubtitle = LocalizedText("No more notifications at the moment.", "اس وقت مزید کوئی اطلاع نہیں ہے۔")

    // Mobile Session Security & Account Deletion
    val securityCenterTitle = LocalizedText("Account Security & Sessions", "اکاؤنٹ سیکیورٹی اور سیشنز")
    val securityCenterSubtitle = LocalizedText(
        "Manage your mobile login session, OTP rate-limit protection, and recent security activity.",
        "اپنے موبائل لاگ ان سیشن، OTP سیکیورٹی اور حالیہ سیکیورٹی سرگرمی کا انتظام کریں۔"
    )
    val primaryDeviceTitle = LocalizedText("This Mobile Device (Primary)", "یہ موبائل ڈیوائس (پرائمری)")
    val primarySessionBadge = LocalizedText("Verified Session", "تصدیق شدہ سیشن")
    val mobileAuthProtectionTitle = LocalizedText("Active Auth Hardening", "فعال اکاؤنٹ سیکیورٹی")
    val mobileAuthProtectionBody = LocalizedText(
        "OTP rate limiting (3 req/10m), 5-attempt lockout, single-use refresh token rotation, and verified Firestore access rules are active.",
        "OTP ریٹ لمٹنگ، 5 غلط کوششوں پر لاک آؤٹ، ریفریش ٹوکن روٹیشن اور فائر اسٹور سیکیورٹی رولز فعال ہیں۔"
    )
    val otherMobileSessionsTitle = LocalizedText("Previous Mobile Sessions", "سابقہ موبائل سیشنز")
    val noOtherSessionsNote = LocalizedText(
        "Only this verified mobile device is currently active.",
        "اس وقت صرف یہی تصدیق شدہ موبائل ڈیوائس فعال ہے۔"
    )
    val revokeDeviceBtn = LocalizedText("Log Out", "لاگ آؤٹ")
    val revokeAllOtherSessionsBtn = LocalizedText("Log Out Other Sessions", "دیگر تمام سیشنز لاگ آؤٹ کریں")
    val deviceRevokedToast = LocalizedText("Session revoked immediately.", "سیشن فوری طور پر منسوخ کر دیا گیا۔")
    val allSessionsRevokedToast = LocalizedText("Other sessions logged out.", "دیگر سیشنز لاگ آؤٹ کر دیے گئے۔")
    val cancelLinkBtn = LocalizedText("Cancel", "منسوخ کریں")
    val securityActivityTitle = LocalizedText("Security Activity", "سیکیورٹی سرگرمی")
    val noSecurityActivityNote = LocalizedText("No recent security alerts or login events.", "کوئی حالیہ سیکیورٹی ایونٹ موجود نہیں۔")
    val deleteAccountBtn = LocalizedText("Delete Account", "اکاؤنٹ حذف کریں")
    val deleteAccountConfirmTitle = LocalizedText("Delete Trust Service Account?", "ٹرسٹ سروس اکاؤنٹ حذف کریں؟")
    val deleteAccountConfirmBody = LocalizedText(
        "This permanently revokes your mobile sessions and removes your profile and personal logs from Trust Service. Active bookings history may require recent login verification.",
        "اس سے آپ کے موبائل سیشنز منسوخ اور پروفائل و ذاتی ریکارڈ مستقل طور پر حذف ہو جائیں گے۔"
    )
    val deleteAccountFinalCta = LocalizedText("Permanently Delete", "مستقل حذف کریں")
    val accountDeletedToast = LocalizedText("Your account has been deleted.", "آپ کا اکاؤنٹ حذف کر دیا گیا ہے۔")
    val recentLoginRequiredError = LocalizedText(
        "For your security, please sign out and sign in again before deleting your account.",
        "سیکیورٹی کے لیے براہ کرم دوبارہ لاگ ان کر کے اکاؤنٹ حذف کریں۔"
    )

    // Real GPS, Maps, Push Notifications, Cloud Media, Payments & Payouts
    val detectGpsAreaBtn = LocalizedText("My GPS", "میرا GPS")
    val pickOnMapBtn = LocalizedText("Pick on Map", "نقشے پر چنیں")
    val fullMapBtn = LocalizedText("Full Map", "مکمل نقشہ")
    val mapPickerTitle = LocalizedText("Pin Location in App", "ایپ کے اندر مقام چنیں")
    val mapPickerHint = LocalizedText(
        "Drag or tap the map to place the pin at your exact spot",
        "نقشہ کھسکائیں یا ٹیپ کر کے پن اپنی درست جگہ پر رکھیں"
    )
    val confirmThisLocationBtn = LocalizedText("Set This Location", "یہ مقام سیٹ کریں")
    val locatingAddressLabel = LocalizedText("Finding address...", "پتہ تلاش کیا جا رہا ہے...")
    val gpsDetectingLabel = LocalizedText("Fetching live GPS coordinates...", "لائیو GPS لوکیشن حاصل کی جا رہی ہے...")
    val openInMapsBtn = LocalizedText("Open in Maps", "گوگل میپس میں کھولیں")
    val gpsPermissionDeniedNote = LocalizedText(
        "Location permission denied — you can still pick any city & area below.",
        "لوکیشن کی اجازت نہیں دی گئی — آپ نیچے سے کوئی بھی شہر اور علاقہ منتخب کر سکتے ہیں۔"
    )
    val enablePushAlertsTitle = LocalizedText("Enable Device Push Alerts", "موبائل پش الرٹس آن کریں")
    val enablePushAlertsSubtitle = LocalizedText(
        "Allow Android notifications for instant booking status & provider arrival alerts.",
        "بکنگ اپڈیٹس اور ماہر کی آمد کے فوری الرٹس کے لیے نوٹیفکیشن کی اجازت دیں۔"
    )
    val enablePushAlertsBtn = LocalizedText("Allow Alerts", "اجازت دیں")
    val pushAlertsActiveChip = LocalizedText("Device Alerts Active", "پش الرٹس فعال ہیں")
    val cloudEncryptedSavedChip = LocalizedText("Cloud Encrypted • Saved", "کلاؤڈ میں محفوظ")
    val paymentTidLabel = LocalizedText("Transaction ID (TID) / Reference", "ٹرانزیکشن آئی ڈی (TID) / حوالہ")
    val paymentTidHint = LocalizedText("e.g., TID 84920144 or sender 03XX-XXXXXXX", "مثلاً TID 84920144 یا بھیجنے والے کا نمبر")
    val paymentReceiptLabel = LocalizedText("Payment Receipt Screenshot (Optional)", "ادائیگی کی رسید کا اسکرین شاٹ (اختیاری)")
    val attachReceiptBtn = LocalizedText("Attach Receipt Image", "رسید کی تصویر منسلک کریں")
    val receiptAttachedBadge = LocalizedText("Receipt Attached", "رسید منسلک ہو گئی")
    val transferInstructionsNote = LocalizedText(
        "Send payment via JazzCash or EasyPaisa and enter your TID so the provider & admin can verify.",
        "جاز کیش یا ایزی پیسہ سے ادائیگی کے بعد TID درج کریں تاکہ تصدیق ہو سکے۔"
    )
    val invalidTidError = LocalizedText(
        "Enter a valid Transaction ID or sender reference (at least 5 characters).",
        "درست ٹرانزیکشن آئی ڈی (TID) یا کم از کم 5 حروف کا حوالہ درج کریں۔"
    )
    val payoutHolderTitleLabel = LocalizedText("Account Holder Name", "اکاؤنٹ ہولڈر کا نام")
    val payoutHolderTitleHint = LocalizedText("e.g., Kamran Khan", "مثلاً کامران خان")
    val payoutBankNameLabel = LocalizedText("Bank Name", "بینک کا نام")
    val payoutBankNameHint = LocalizedText("e.g., Meezan Bank / HBL / Alfalah", "مثلاً میزان بینک / HBL / الفلاح")
    val payoutIbanOrAccountHint = LocalizedText("PK IBAN (24 chars) or 10–18 digit account", "PK IBAN (24 حروف) یا 10-18 ہندسوں کا اکاؤنٹ")
    val invalidWalletPhoneError = LocalizedText(
        "Enter a valid Pakistan mobile number (03XXXXXXXXX) for JazzCash/EasyPaisa.",
        "جاز کیش / ایزی پیسہ کے لیے درست پاکستانی موبائل نمبر (03XXXXXXXXX) درج کریں۔"
    )
    val invalidBankNameError = LocalizedText("Enter your Bank Name.", "براہ کرم اپنے بینک کا نام درج کریں۔")
    val invalidBankAccountError = LocalizedText(
        "Enter a valid PK IBAN (starts with PK, 24 chars) or 10–18 digit account number.",
        "درست PK IBAN (24 حروف) یا 10 سے 18 ہندسوں کا بینک اکاؤنٹ نمبر درج کریں۔"
    )
    val invalidHolderTitleError = LocalizedText("Enter the Account Holder Name.", "اکاؤنٹ ہولڈر کا نام درج کریں۔")
    val payoutVerificationHonestNote = LocalizedText(
        "Customers pay providers directly on service completion (Cash on Visit). No bank account or withdrawal details are collected.",
        "کسٹمر کام مکمل ہونے پر براہِ راست ماہر کو ادائیگی کرتے ہیں۔ کوئی بینک یا ودڈرال تفصیل درکار نہیں۔",
        "پیرودونکي د کار له بشپړیدو وروسته مخامخ کاریګر ته پیسې ورکوي."
    )
    val savedDefaultChip = LocalizedText("Saved Default", "محفوظ شدہ اکاؤنٹ")

    // In-App Admin Panel
    val adminPanelTitle = LocalizedText("Admin Panel", "ایڈمن پینل")
    val adminPanelSubtitle = LocalizedText("Review KYC, complaints & payouts", "تصدیق، شکایات اور ادائیگیوں کا جائزہ")
    val adminTabKyc = LocalizedText("KYC", "تصدیق")
    val adminTabComplaints = LocalizedText("Tickets", "شکایات")
    val adminTabPayouts = LocalizedText("Payouts", "ادائیگیاں")
    val adminTabAudit = LocalizedText("Audit", "آڈٹ لاگ")
    val adminFilterPending = LocalizedText("Pending", "زیر التواء")
    val adminFilterAll = LocalizedText("All", "سب")
    val adminIdentityVerifiedLabel = LocalizedText("CNIC / Identity Checked", "شناختی کارڈ چیک ہو گیا")
    val adminQualificationCheckedLabel = LocalizedText("Skill / Certificate Checked", "ہنر / سرٹیفکیٹ چیک ہو گیا")
    val adminNoteLabel = LocalizedText("Admin Review Note", "ایڈمن نوٹ")
    val adminNoteHint = LocalizedText("Reason or verification note...", "وجہ یا تصدیقی نوٹ لکھیں...")
    val adminApproveBtn = LocalizedText("Approve", "منظور کریں")
    val adminMoreInfoBtn = LocalizedText("More Info", "مزید معلومات")
    val adminRejectBtn = LocalizedText("Reject", "مسترد کریں")
    val adminSuspendBtn = LocalizedText("Suspend", "معطل کریں")
    val adminActivateBtn = LocalizedText("Activate", "فعال کریں")
    val adminViewKycDocBtn = LocalizedText("Inspect Uploaded KYC Photo", "اپ لوڈ شدہ تصویر دیکھیں")
    val adminResolutionLabel = LocalizedText("Resolution Note", "حل / جواب")
    val adminResolutionHint = LocalizedText("Action taken or reply to user...", "کی گئی کارروائی یا صارف کو جواب لکھیں...")
    val adminInReviewBtn = LocalizedText("In Review", "زیر غور")
    val adminResolveBtn = LocalizedText("Resolve", "حل کریں")
    val adminDismissBtn = LocalizedText("Dismiss", "خارج کریں")
    val adminMarkPaidBtn = LocalizedText("Mark Paid", "ادا شدہ")
    val adminNoPendingKyc = LocalizedText("No providers awaiting KYC review.", "تصدیق کے لیے کوئی ماہر زیر التواء نہیں۔")
    val adminNoComplaints = LocalizedText("No support complaints right now.", "اس وقت کوئی شکایت موجود نہیں۔")
    val adminNoWithdrawals = LocalizedText("No withdrawal requests in queue.", "ادائیگی کی کوئی درخواست موجود نہیں۔")
    val adminNoAuditLogs = LocalizedText("No admin audit actions recorded yet.", "ابھی کوئی ایڈمن آڈٹ ریکارڈ موجود نہیں۔")
    val adminActionSuccessToast = LocalizedText("Admin decision saved & user notified.", "ایڈمن فیصلہ محفوظ ہو گیا اور صارف کو اطلاع دے دی گئی۔")

    // Help & Support + Privacy & Terms (Play Store Launch Prep)
    val supportLegalSectionTitle = LocalizedText("Support & Legal", "مدد اور قانونی معلومات")
    val helpSupportTitle = LocalizedText("Help & Support", "مدد اور سپورٹ")
    val helpSupportSubtitle = LocalizedText("FAQs, booking help & submit a ticket", "سوالات، رہنمائی اور شکایت درج کریں")
    val faqSectionTitle = LocalizedText("Frequently Asked Questions", "عام پوچھے جانے والے سوالات")
    val contactSupportEmailTitle = LocalizedText("Email Support Team", "سپورٹ ٹیم کو ای میل کریں")
    val contactSupportEmailBtn = LocalizedText("Send Email", "ای میل بھیجیں")
    val submitTicketTitle = LocalizedText("Report an Issue / Support Ticket", "مسئلہ یا شکایت درج کریں")
    val ticketTopicLabel = LocalizedText("Topic", "موضوع")
    val ticketBookingIdLabel = LocalizedText("Booking ID (Optional)", "بکنگ آئی ڈی (اختیاری)")
    val ticketBookingIdHint = LocalizedText("e.g., MD20261208-0012", "مثلاً MD20261208-0012")
    val ticketDescriptionLabel = LocalizedText("Describe your issue", "اپنے مسئلے کی تفصیل لکھیں")
    val ticketDescriptionHint = LocalizedText("Tell us what happened so our Pakistan support team can help...", "تفصیل لکھیں تاکہ ہماری ٹیم مدد کر سکے...")
    val submitTicketBtn = LocalizedText("Submit Ticket", "ٹکٹ جمع کرائیں")
    val ticketSubmittedToast = LocalizedText("Support ticket submitted. Track status below.", "شکایت جمع ہو گئی۔ نیچے اسٹیٹس دیکھیں۔")
    val myTicketsTitle = LocalizedText("My Support Tickets", "میری جمع کردہ شکایات")
    val noTicketsYet = LocalizedText("You have not submitted any support tickets.", "آپ نے ابھی تک کوئی شکایت درج نہیں کی۔")
    val privacyTermsTitle = LocalizedText("Privacy & Terms", "پرائیویسی اور شرائط", "محرمیت او شرایط")
    val privacyTermsSubtitle = LocalizedText("Permissions, data safety & service rules", "اجازتیں، ڈیٹا تحفظ اور سروس کے اصول", "اجازې، د معلوماتو خوندیتوب او اصول")
    val privacyTabLabel = LocalizedText("Privacy Policy", "پرائیویسی پالیسی", "د محرمیت پالیسي")
    val termsTabLabel = LocalizedText("Terms of Service", "سروس کی شرائط", "د خدمت شرایط")

    // Availability & Schedule
    val availabilityTitle = LocalizedText("Availability & Schedule", "دستیابی اور شیڈول", "شتون او مهالویش")
    val availabilitySubtitle = LocalizedText("Manage your availability and view bookings", "اپنی دستیابی اور بکنگز کا انتظام کریں", "خپل شتون او بکینګونه اداره کړئ")
    val myScheduleTab = LocalizedText("My Schedule", "میرا شیڈول", "زما مهالویش")
    val setAvailabilityTab = LocalizedText("Set Availability", "دستیابی سیٹ کریں", "شتون وټاکئ")
    val thisWeekLabel = LocalizedText("This Week", "اس ہفتے", "دا اونۍ")
    val setNewAvailabilityCta = LocalizedText("Set New Availability", "نئی دستیابی سیٹ کریں", "نوی شتون وټاکئ")
    val saveAvailabilityCta = LocalizedText("Save Availability", "دستیابی محفوظ کریں", "شتون خوندي کړئ")
    val availabilitySavedToast = LocalizedText("Availability schedule updated.", "شیڈول محفوظ کر دیا گیا۔", "مهالویش تازه شو.")
    val noBookingsForDay = LocalizedText("No bookings scheduled for this day.", "اس دن کوئی بکنگ موجود نہیں۔", "پدې ورځ کوم بکینګ نشته.")
    val workingDaysLabel = LocalizedText("Working Days", "کام کے دن", "د کار ورځې")
    val workingHoursLabel = LocalizedText("Working Hours", "کام کے اوقات", "د کار ساعتونه")
    val acceptingBookingsLabel = LocalizedText("Accepting New Bookings", "نئی بکنگز قبول کریں", "نوي بکینګونه منل")
    val acceptingBookingsSub = LocalizedText("Show your profile as online in city searches", "اپنے شہر کی تلاش میں آن لائن نظر آئیں", "په خپل ښار کې آنلاین ښکاره شئ")

    // Reviews & Ratings
    val reviewsRatingsTitle = LocalizedText("Reviews & Ratings", "ریویوز اور ریٹنگز", "نظرونه او درجه بندي")
    val reviewsRatingsSubtitle = LocalizedText("See what others say about our services", "دیکھیں صارفین ہماری سروسز کے بارے میں کیا کہتے ہیں", "وګورئ نور خلک زموږ د خدماتو په اړه څه وایي")
    val outOfFiveLabel = LocalizedText("out of 5", "5 میں سے", "له 5 څخه")
    val recentReviewsTitle = LocalizedText("Recent Reviews", "حالیہ ریویوز", "وروستي نظرونه")
    val writeAReviewCta = LocalizedText("Write a Review", "ریویو لکھیں", "نظر ولیکئ")
    val noReviewsYet = LocalizedText("No reviews yet. Complete a booking to leave the first rating.", "ابھی کوئی ریویو موجود نہیں۔", "تر اوسه کوم نظر نشته.")
    val noCompletedBookingToReview = LocalizedText(
        "Complete a booking first to share a verified rating.",
        "ریویو دینے کے لیے پہلے کوئی بکنگ مکمل کریں۔",
        "د نظر ورکولو لپاره لومړی یو بکینګ بشپړ کړئ."
    )
    val selectBookingToReviewTitle = LocalizedText("Choose Completed Booking", "مکمل شدہ بکنگ منتخب کریں", "بشپړ شوی بکینګ غوره کړئ")
    val allRatingsChip = LocalizedText("All", "سب", "ټول")

    // Help & Support Enhanced
    val helpHeroSubtitle = LocalizedText("We're here to help you anytime", "ہم ہر وقت آپ کی مدد کے لیے حاضر ہیں", "موږ هر وخت ستاسو مرستې ته چمتو یو")
    val searchHelpHint = LocalizedText("Search for help...", "مدد تلاش کریں...", "د مرستې لټون وکړئ...")
    val helpGridFaqsTitle = LocalizedText("FAQs", "عام سوالات", "عامې پوښتنې")
    val helpGridFaqsSub = LocalizedText("Find quick answers", "فوری جوابات پائیں", "چټک ځوابونه ومومئ")
    val helpGridGuidesTitle = LocalizedText("Video Guides", "رہنمائی ویڈیوز", "لارښوونې")
    val helpGridGuidesSub = LocalizedText("Learn step by step", "مرحلہ وار سیکھیں", "په ترتیب سره زده کړئ")
    val helpGridContactTitle = LocalizedText("Contact Us", "ہم سے رابطہ", "موږ سره اړیکه")
    val helpGridContactSub = LocalizedText("Get in touch", "رابطہ کریں", "اړیکه ونیسئ")
    val helpGridLiveTitle = LocalizedText("Live Support", "لائیو سپورٹ", "ژوندۍ مرسته")
    val helpGridLiveSub = LocalizedText("Chat with us", "ٹکٹ بھیجیں", "موږ سره خبرې وکړئ")
    val popularTopicsTitle = LocalizedText("Popular Topics", "مشہور موضوعات", "مشهور موضوعات")
    val immediateHelpTitle = LocalizedText("Need immediate help?", "فوری مدد چاہیے؟", "سمدستي مرسته غواړئ؟")
    val immediateHelpSub = LocalizedText("Chat with our support team", "ہماری سپورٹ ٹیم کو لکھیں", "زموږ د ملاتړ ټیم ته ولیکئ")
    val supportChatNowCta = LocalizedText("Chat Now", "ابھی لکھیں", "اوس ولیکئ")
    val quickGuidesDialogTitle = LocalizedText("Step-by-Step Guides", "مرحلہ وار رہنمائی", "ګام په ګام لارښود")

    // Terms & Conditions + Privacy Policy Standalone
    val termsTitle = LocalizedText("Terms & Conditions", "شرائط و ضوابط", "شرایط او مقررات")
    val termsSubtitle = LocalizedText("Please read our terms and conditions carefully before using the app.", "ایپ استعمال کرنے سے پہلے ہماری شرائط و ضوابط توجہ سے پڑھیں۔", "مهرباني وکړئ د اپلیکیشن کارولو دمخه زموږ شرایط ولولئ.")
    val agreeTermsCheckbox = LocalizedText("I agree to the Terms & Conditions", "میں شرائط و ضوابط سے متفق ہوں", "زه له شرایطو او مقرراتو سره موافق یم")
    val continueBtn = LocalizedText("Continue", "جاری رکھیں", "ادامه ورکړئ")
    val termsAcceptedToast = LocalizedText("Terms & Conditions accepted.", "شرائط و ضوابط قبول کر لیے گئے۔", "شرایط ومنل شول.")
    val privacyPolicyTitle = LocalizedText("Privacy Policy", "پرائیویسی پالیسی", "د محرمیت پالیسي")
    val privacyPolicySubtitle = LocalizedText("Your privacy is important to us. Here's how we protect your data.", "آپ کی پرائیویسی ہمارے لیے اہم ہے۔ جانیں ہم آپ کا ڈیٹا کیسے محفوظ رکھتے ہیں۔", "ستاسو محرمیت زموږ لپاره مهمه ده.")
    val iUnderstandBtn = LocalizedText("I Understand", "میں سمجھ گیا", "زه پوه شوم")
    val privacyAckToast = LocalizedText("Privacy Policy acknowledged.", "پرائیویسی پالیسی کی تصدیق ہو گئی۔", "د محرمیت پالیسي تایید شوه.")

    // App Settings
    val appSettingsTitle = LocalizedText("App Settings", "ایپ سیٹنگز", "د اپلیکیشن تنظیمات")
    val appSettingsSubtitle = LocalizedText("Customize your app experience", "اپنے ایپ کے تجربے کو حسب ضرورت بنائیں", "خپل اپلیکیشن تنظیم کړئ")
    val appearanceSection = LocalizedText("Appearance", "ظاہری شکل", "بڼه")
    val themeModeLabel = LocalizedText("Theme Mode", "تھیم موڈ", "د رنګ حالت")
    val themeModeSub = LocalizedText("Choose app theme", "ایپ کی تھیم منتخب کریں", "د اپلیکیشن رنګ غوره کړئ")
    val themeLight = LocalizedText("Light", "لائٹ", "روښانه")
    val themeDark = LocalizedText("Dark", "ڈارک", "تیاره")
    val themeAuto = LocalizedText("Auto", "آٹو", "خپلسری")
    val selectLanguageSub = LocalizedText("Select your language", "اپنی زبان منتخب کریں", "خپله ژبه وټاکئ")
    val notificationsSection = LocalizedText("Notifications", "نوٹیفکیشنز", "خبرتیاوې")
    val pushNotifsLabel = LocalizedText("Push Notifications", "پش نوٹیفکیشنز", "پش خبرتیاوې")
    val pushNotifsSub = LocalizedText("Get updates and alerts", "اپڈیٹس اور الرٹس حاصل کریں", "تازه خبرونه ترلاسه کړئ")
    val emailNotifsLabel = LocalizedText("Email Notifications", "ای میل نوٹیفکیشنز", "ایمیل خبرتیاوې")
    val emailNotifsSub = LocalizedText("Receive emails", "ای میل اپڈیٹس حاصل کریں", "ایمیلونه ترلاسه کړئ")
    val otherSettingsSection = LocalizedText("Other Settings", "دیگر سیٹنگز", "نور تنظیمات")
    val clearCacheLabel = LocalizedText("Clear Cache", "کیش صاف کریں", "حافظه پاکول")
    val clearCacheSub = LocalizedText("Free up storage", "اسٹوریج خالی کریں", "ذخیره خالي کړئ")
    val cacheClearedToast = LocalizedText("App cache cleared.", "ایپ کیش صاف کر دی گئی۔", "د اپلیکیشن حافظه پاکه شوه.")
    val aboutAppTitle = LocalizedText("About App", "ایپ کے بارے میں", "د اپلیکیشن په اړه")
    val aboutAppSubtitle = LocalizedText("A Smarter Pakistan, Trusted Services", "مضبوط پاکستان، قابل اعتماد خدمات", "هوښیار پاکستان، باوري خدمات")
    val resetSettingsBtn = LocalizedText("Reset Settings", "سیٹنگز ری سیٹ کریں", "تنظیمات بیا تنظیم کړئ")
    val resetSettingsConfirmTitle = LocalizedText("Reset App Settings?", "سیٹنگز ری سیٹ کریں؟", "تنظیمات بیا تنظیم کړئ؟")
    val resetSettingsConfirmBody = LocalizedText(
        "Theme will switch to Auto, language to English, and notification preferences to defaults.",
        "تھیم آٹو، زبان انگلش اور نوٹیفکیشن سیٹنگز ڈیفالٹ پر آ جائیں گی۔",
        "رنګ به خپلسري، ژبه انګلیسي او خبرتیاوې به عادي حالت ته ستنې شي."
    )
    val settingsResetToast = LocalizedText("Settings reset to defaults.", "سیٹنگز ڈیفالٹ پر واپس آ گئیں۔", "تنظیمات بیا تنظیم شول.")

    // Select Language
    val selectLanguageTitle = LocalizedText("Select Language", "زبان منتخب کریں", "ژبه وټاکئ")
    val selectLanguageSubtitle = LocalizedText("Choose your preferred language to continue with the app.", "ایپ جاری رکھنے کے لیے اپنی پسندیدہ زبان منتخب کریں۔", "د دوام لپاره خپله غوره ژبه وټاکئ.")
    val languageTipBanner = LocalizedText("You can change the language later from app settings.", "آپ بعد میں ایپ سیٹنگز سے زبان تبدیل کر سکتے ہیں۔", "تاسو کولی شئ وروسته له تنظیماتو څخه ژبه بدله کړئ.")

    // Logout Confirmation
    val logoutTitle = LocalizedText("Logout", "لاگ آؤٹ", "وتل")
    val logoutConfirmQuestion = LocalizedText("Are you sure you want to logout from Trust Service?", "کیا آپ واقعی ٹرسٹ سروس سے لاگ آؤٹ کرنا چاہتے ہیں؟", "ایا تاسو ډاډه یاست چې له ټرسټ سروس څخه وتل غواړئ؟")
    val yesLogoutBtn = LocalizedText("Yes, Logout", "جی ہاں، لاگ آؤٹ", "هو، وځم")
    val logoutSafeNotice = LocalizedText("Don't worry, your data is safe. You can log in again anytime.", "فکر نہ کریں، آپ کا ڈیٹا محفوظ ہے۔ آپ کسی بھی وقت دوبارہ لاگ ان کر سکتے ہیں۔", "اندیښنه مه کوئ، ستاسو معلومات خوندي دي.")

    // About App rows
    val appVersionLabel = LocalizedText("App Version", "ایپ ورژن", "د اپلیکیشن نسخه")
    val latestBadge = LocalizedText("Latest", "تازہ ترین", "وروستۍ")
    val developedByLabel = LocalizedText("Developed By", "تیار کردہ", "جوړ شوی د")
    val developedByValue = LocalizedText("Trust Service Team • Pakistan", "ٹرسٹ سروس ٹیم • پاکستان", "د ټرسټ سروس ټیم • پاکستان")
    val contactUsLabel = LocalizedText("Contact Us", "ہم سے رابطہ", "موږ سره اړیکه")
    val websiteLabel = LocalizedText("Platform Coverage", "سروس کوریج", "د خدماتو سیمه")
    val websiteValue = LocalizedText("Major Cities Across Pakistan", "پاکستان کے تمام بڑے شہر", "د پاکستان ټول لوی ښارونه")
    val madeWithLoveFooter = LocalizedText("Made with ❤️ in Pakistan", "پاکستان کے لیے محبت سے بنایا گیا", "د پاکستان لپاره په مینه جوړ شوی")

    // Home v2 Carousel, 4x2 More tile & Support Card
    val moreCategoryLabel = LocalizedText("More", "مزید", "نور")
    val support24x7Title = LocalizedText("Help & Support", "مدد اور سپورٹ", "مرسته او ملاتړ")
    val support24x7Subtitle = LocalizedText("Questions about bookings? Reach our support team", "بکنگ سے متعلق مدد کے لیے ہم سے رابطہ کریں", "د بکینګ مرستې لپاره موږ سره اړیکه ونیسئ")
    val supportHeroHeadline = LocalizedText("Need Help With\na Booking?", "بکنگ میں مدد\nچاہیے؟", "په بکینګ کې\nمرسته غواړئ؟")
    val supportHeroTagline = LocalizedText("Submit a ticket or reach our support desk", "ٹکٹ جمع کرائیں یا سپورٹ ڈیسک سے رابطہ کریں", "ټیکټ وسپارئ یا مرستې څانګې سره اړیکه ونیسئ")
    val getHelpCta = LocalizedText("Get Help", "مدد حاصل کریں", "مرسته ترلاسه کړئ")
    val promoCodeBadge = LocalizedText("No Hidden Fees", "کوئی اضافی فیس نہیں", "اضافي فیس نشته")

    // Guest browsing, Call/WhatsApp, Choose Another Provider, Estimated Rates & Privacy Link
    const val PRIVACY_POLICY_URL = "https://trustservice.pk/privacy-policy"
    const val SUPPORT_EMAIL = "shwebstudio1@gmail.com"
    val browseWithoutLoginCta = LocalizedText("Browse Services First", "لاگ ان کے بغیر خدمات دیکھیں", "له ننوتلو پرته خدمات وګورئ")
    val guestModeSignInBanner = LocalizedText("Sign in to book, chat, or save your requests.", "بکنگ، چیٹ اور آرڈرز کے لیے سائن ان کریں۔", "د بکینګ او چټ لپاره ننوځئ.")
    val signInToBookTitle = LocalizedText("Sign in to continue", "جاری رکھنے کے لیے سائن ان کریں", "د دوام لپاره ننوځئ")
    val signInToBookBody = LocalizedText(
        "Create a quick account or continue with Google to send your booking request to this provider.",
        "اس ماہر کو بکنگ درخواست بھیجنے کے لیے سائن ان کریں یا گوگل کے ساتھ جاری رکھیں۔",
        "دې کاریګر ته د بکینګ لیږلو لپاره ننوځئ."
    )
    val signInShortCta = LocalizedText("Sign In", "سائن ان", "ننوتل")
    val whatsappProviderCta = LocalizedText("WhatsApp", "واٹس ایپ", "واټس اپ")
    val whatsappUnavailableToast = LocalizedText(
        "WhatsApp is not installed or provider number is unavailable.",
        "واٹس ایپ دستیاب نہیں یا ماہر کا نمبر موجود نہیں۔",
        "واټس اپ شتون نلري یا د کاریګر نمبر نشته."
    )
    val directMsgCta = LocalizedText("Direct Msg", "ڈائریکٹ میسج", "مستقیم پیغام")
    val directChatSubtitle = LocalizedText("Direct Message", "ڈائریکٹ میسج", "مستقیم پیغام")
    val directChatSelfError = LocalizedText(
        "You cannot message your own provider profile.",
        "آپ اپنے خود کے پروفائل کو میسج نہیں کر سکتے۔",
        "تاسو خپل پروفایل ته پیغام نشئ لیږلی."
    )
    val directChatNoMessagesHint = LocalizedText(
        "Start a direct conversation with this provider about rates, timing, or work details.",
        "ریٹ، وقت یا کام کی تفصیل پوچھنے کے لیے اس ماہر سے براہِ راست بات شروع کریں۔",
        "د بیې، وخت یا کار د جزیاتو لپاره له دې کاریګر سره مستقیم پیغام پیل کړئ."
    )
    val estimatedRateLabel = LocalizedText("Estimated Rate", "اندازاً ریٹ", "اټکل شوې بیه")
    val startingFromPrefix = LocalizedText("From", "شروع از", "له")
    val quoteAfterInspectionLabel = LocalizedText("Quote on visit", "معائنہ کے بعد قیمت", "د لیدنې وروسته بیه")
    val payDirectlyOnVisitNote = LocalizedText(
        "Pay the agreed amount directly to the provider after work is completed (Cash on Visit).",
        "کام مکمل ہونے پر طے شدہ رقم براہِ راست ماہر کو نقد ادا کریں۔",
        "د کار بشپړیدو وروسته طے شوې پیسې مخامخ کاریګر ته ورکړئ."
    )
    val chooseAnotherProviderCta = LocalizedText("Choose Another Provider", "دوسرا کاریگر چنیں", "بل کاریګر غوره کړئ")
    val noReplyChooseAnotherHint = LocalizedText(
        "No reply yet? You can cancel and choose another available provider right away.",
        "ابھی جواب نہیں ملا؟ آپ یہ درخواست منسوخ کر کے دوسرا دستیاب کاریگر چن سکتے ہیں۔",
        "لا تر اوسه ځواب نشته؟ تاسو کولی شئ بل کاریګر غوره کړئ."
    )
    val openPrivacyWebLinkCta = LocalizedText("Open Online Privacy Policy", "آن لائن پرائیویسی پالیسی کھولیں", "آنلاین د محرمیت پالیسي پرانیزئ")
    val confirmCancelTitle = LocalizedText("Cancel Booking?", "بکنگ منسوخ کریں؟", "بکینګ لغوه کړئ؟")
    val confirmCancelBody = LocalizedText("Are you sure you want to cancel this booking request?", "کیا آپ واقعی یہ بکنگ درخواست منسوخ کرنا چاہتے ہیں؟", "ایا تاسو ډاډه یاست چې دا بکینګ لغوه کړئ؟")
    val confirmActionBtn = LocalizedText("Yes, Confirm", "جی ہاں", "هو")
    val keepBookingBtn = LocalizedText("Keep Booking", "واپس", "پاتې شی")
    val retryBtn = LocalizedText("Retry", "دوبارہ کوشش کریں", "بیا هڅه وکړئ")

    // Custom Provider Categories & Location Search (Buyer + Provider)
    val addNewCategoryBtn = LocalizedText("Add New Category", "نئی کیٹیگری شامل کریں", "نوې کټګوري اضافه کړئ")
    val newCategoryTitle = LocalizedText("Create New Category", "نئی کیٹیگری بنائیں", "نوې کټګوري جوړه کړئ")
    val newCategoryNameLabel = LocalizedText("Category Name (English)", "کیٹیگری کا نام", "د کټګورۍ نوم")
    val newCategoryNameHint = LocalizedText("e.g., Solar Technician, Welder", "مثلاً سولر ٹیکنیشن، ویلڈر")
    val newCategoryUrduLabel = LocalizedText("Urdu Name (Optional)", "اردو نام (اختیاری)")
    val newCategoryUrduHint = LocalizedText("e.g., سولر ٹیکنیشن", "مثلاً سولر ٹیکنیشن")
    val newCategoryIconLabel = LocalizedText("Choose Icon", "آئیکن منتخب کریں")
    val addAndSelectCategoryBtn = LocalizedText("Add & Select", "شامل کریں اور منتخب کریں")
    val categoryCreatedToast = LocalizedText("Category added!", "نئی کیٹیگری شامل ہو گئی!")
    val searchCategoriesPlaceholder = LocalizedText("Search categories...", "کیٹیگری تلاش کریں...")
    val serviceCategoryLabel = LocalizedText("Category", "کیٹیگری")
    val noMatchingCategoriesLabel = LocalizedText("No matching category found. Add a new one below!", "کوئی ملتی جلتی کیٹیگری نہیں ملی۔ نیچے نئی شامل کریں!")
    val invalidCategoryNameError = LocalizedText("Enter at least 2 characters for the category name.", "کیٹیگری کا نام کم از کم 2 حروف کا درج کریں۔")

    val noMatchingLocationsLabel = LocalizedText("No matching city or area found.", "کوئی ملتا جلتا شہر یا علاقہ نہیں ملا۔")
    val searchOnMapActionLabel = LocalizedText("Search on Map", "نقشے پر تلاش کریں")
    val mapSearchPlaceholder = LocalizedText("Search city, sector, or area in Pakistan...", "پاکستان میں شہر، سیکٹر یا علاقہ تلاش کریں...")
    val useGpsNearestAreaBtn = LocalizedText("Use GPS", "GPS استعمال کریں")
    val searchingLocationLabel = LocalizedText("Searching Pakistan locations...", "پاکستان میں مقام تلاش کیا جا رہا ہے...")
    val showingAllCitiesMatchesNote = LocalizedText("Showing matches across Pakistan", "پاکستان بھر سے ملتے جلتے نتائج")

    fun formatPkr(amount: Long, lang: AppLanguage): String {
        val formatter = NumberFormat.getIntegerInstance(Locale.US)
        val num = formatter.format(amount)
        return when (lang) {
            AppLanguage.UR -> "روپے $num"
            AppLanguage.PS -> "PKR $num"
            AppLanguage.EN -> "PKR $num"
        }
    }

    fun formatPktTimestamp(timestamp: Timestamp?): String {
        if (timestamp == null) return "—"
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a 'PKT'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("Asia/Karachi")
        return sdf.format(timestamp.toDate())
    }

    fun formatPktTimeOnly(timestamp: Timestamp?): String {
        if (timestamp == null) return "Now"
        val sdf = SimpleDateFormat("hh:mm a", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("Asia/Karachi")
        return sdf.format(timestamp.toDate())
    }

    fun normalizePakistanPhoneToE164(raw: String): String? {
        val normalized = DigitUtils.normalizeDigits(raw.trim())
        if (normalized.isEmpty() || normalized.any { it.isLetter() }) return null
        val digits = normalized.filter { it.isDigit() }
        return when {
            digits.startsWith("00923") && digits.length == 14 -> "+92${digits.drop(4)}"
            digits.startsWith("923") && digits.length == 12 -> "+$digits"
            digits.startsWith("03") && digits.length == 11 -> "+92${digits.drop(1)}"
            digits.startsWith("3") && digits.length == 10 -> "+92$digits"
            else -> null
        }
    }

    fun sanitizePhoneForDialer(raw: String?): String? {
        val trimmed = DigitUtils.normalizeDigits(raw?.trim().orEmpty())
        if (trimmed.isEmpty()) return null
        if (trimmed.any { it == '*' || it == '#' || it == ',' || it == ';' || it == '?' || it == '&' }) {
            return null
        }
        val hasLeadingPlus = trimmed.startsWith("+")
        val digits = trimmed.filter { it.isDigit() }
        if (digits.length !in 7..15) return null
        return if (hasLeadingPlus) "+$digits" else digits
    }

    fun launchSafeDialer(
        context: Context,
        rawPhone: String?,
        unavailableMessage: String
    ) {
        val safeNumber = sanitizePhoneForDialer(rawPhone)
        if (safeNumber == null) {
            Toast.makeText(context, unavailableMessage, Toast.LENGTH_SHORT).show()
            return
        }
        val dialIntent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", safeNumber, null))
        val launched = runCatching { context.startActivity(dialIntent) }.isSuccess
        if (!launched) {
            Toast.makeText(context, unavailableMessage, Toast.LENGTH_SHORT).show()
        }
    }

    fun launchWhatsAppChat(
        context: Context,
        rawPhone: String?,
        prefilledText: String = "",
        unavailableMessage: String
    ) {
        val normalized = rawPhone?.let { normalizePakistanPhoneToE164(it) }
            ?: sanitizePhoneForDialer(rawPhone)
        val digitsOnly = normalized?.filter { it.isDigit() }.orEmpty()
        if (digitsOnly.length !in 10..15) {
            Toast.makeText(context, unavailableMessage, Toast.LENGTH_SHORT).show()
            return
        }
        val encodedText = if (prefilledText.isNotBlank()) {
            "?text=" + Uri.encode(prefilledText.trim())
        } else {
            ""
        }
        val uri = Uri.parse("https://wa.me/$digitsOnly$encodedText")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        val launched = runCatching { context.startActivity(intent) }.isSuccess
        if (!launched) {
            Toast.makeText(context, unavailableMessage, Toast.LENGTH_SHORT).show()
        }
    }

    fun openExternalUrl(
        context: Context,
        url: String,
        fallbackMessage: String = url
    ) {
        val parsed = runCatching { Uri.parse(url.trim()) }.getOrNull()
        val isHttps = parsed?.scheme?.equals("https", ignoreCase = true) == true
        if (parsed == null || !isHttps) {
            Toast.makeText(context, fallbackMessage, Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_VIEW, parsed)
        val launched = runCatching { context.startActivity(intent) }.isSuccess
        if (!launched) {
            Toast.makeText(context, fallbackMessage, Toast.LENGTH_SHORT).show()
        }
    }

    fun isSafeContentUri(uri: Uri?): Boolean {
        return uri?.scheme?.equals("content", ignoreCase = true) == true
    }
}
