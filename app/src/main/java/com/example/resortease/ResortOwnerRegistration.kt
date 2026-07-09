package com.example.resortease

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.io.ByteArrayOutputStream
import java.util.*

class ResortOwnerRegistration : AppCompatActivity() {

    private lateinit var firestore: FirebaseFirestore
    private lateinit var storage: FirebaseStorage
    private lateinit var auth: FirebaseAuth

    private lateinit var resortName: EditText
    private lateinit var addressDetails: EditText
    private lateinit var barangaySpinner: Spinner
    private lateinit var fullNameOnId: EditText
    private lateinit var idNumber: EditText
    private lateinit var tinNumber: EditText
    private lateinit var radioGroup: RadioGroup
    private lateinit var validIdPreview: ImageView
    private lateinit var birPreview: ImageView
    private lateinit var profileImage: ImageView
    private lateinit var uploadPhotoButton: Button
    private lateinit var uploadBIRButton: Button
    private lateinit var submitDocumentsButton: Button
    private lateinit var backButton: ImageView

    private var validIdUri: Uri? = null
    private var birUri: Uri? = null
    private var profileImageUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_resort_owner_registration)
        enableEdgeToEdge()
        firestore = FirebaseFirestore.getInstance()
        storage = FirebaseStorage.getInstance()
        auth = FirebaseAuth.getInstance()

        // Initialize UI Elements
        resortName = findViewById(R.id.ResortName)
        addressDetails = findViewById(R.id.AddressDetails)
        barangaySpinner = findViewById(R.id.Spinner)
        fullNameOnId = findViewById(R.id.fullNameOnId)
        idNumber = findViewById(R.id.idNumber)
        tinNumber = findViewById(R.id.tinNumber)
        radioGroup = findViewById(R.id.radioGroup)
        validIdPreview = findViewById(R.id.validIdPreview)
        birPreview = findViewById(R.id.birPreview)
        profileImage = findViewById(R.id.profileImage)
        uploadPhotoButton = findViewById(R.id.uploadPhotoButton)
        uploadBIRButton = findViewById(R.id.uploadBIRButton)
        submitDocumentsButton = findViewById(R.id.submitDocumentsButton)
        backButton = findViewById(R.id.backbutton)

        // Click Listeners
        uploadPhotoButton.setOnClickListener { selectImage(REQUEST_CODE_VALID_ID) }
        uploadBIRButton.setOnClickListener { selectImage(REQUEST_CODE_BIR) }
        submitDocumentsButton.setOnClickListener { submitData() }
        backButton.setOnClickListener { startActivity(Intent(this, accountSetting::class.java)) }
        profileImage.setOnClickListener { selectImage(REQUEST_CODE_PROFILE_IMAGE) }
    }

    private fun selectImage(requestCode: Int) {
        val options = arrayOf("Take Photo", "Choose from Gallery")
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Select Image")
        builder.setItems(options) { _, which ->
            when (which) {
                0 -> openCamera(requestCode) // Take Photo
                1 -> openGallery(requestCode) // Choose from Gallery
            }
        }
        builder.show()
    }

    private fun openCamera(requestCode: Int) {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        startActivityForResult(intent, requestCode)
    }

    private fun openGallery(requestCode: Int) {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.type = "image/*"
        startActivityForResult(intent, requestCode)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == Activity.RESULT_OK && data != null) {
            val imageUri: Uri? = data.data
            val bitmap: Bitmap? = data.extras?.get("data") as? Bitmap

            when (requestCode) {
                REQUEST_CODE_VALID_ID -> {
                    validIdUri = imageUri ?: saveBitmapToUri(bitmap)
                    validIdPreview.setImageURI(validIdUri)
                }
                REQUEST_CODE_BIR -> {
                    birUri = imageUri ?: saveBitmapToUri(bitmap)
                    birPreview.setImageURI(birUri)
                }
                REQUEST_CODE_PROFILE_IMAGE -> {
                    profileImageUri = imageUri ?: saveBitmapToUri(bitmap)
                    profileImage.setImageURI(profileImageUri)
                }
            }
        }
    }

    private fun saveBitmapToUri(bitmap: Bitmap?): Uri? {
        bitmap ?: return null
        val bytes = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bytes)
        val path = MediaStore.Images.Media.insertImage(contentResolver, bitmap, "CapturedImage", null)
        return Uri.parse(path)
    }
    // Function to check if a string is a valid integer
    // Function to validate ID number based on the selected ID type
    private fun isValidIdNumber(idNumber: String, idType: String): Boolean {
        return when (idType) {
            "National ID" -> {
                // National ID: Exactly 12 digits
                val regex = "^[0-9]{12}$"
                idNumber.matches(regex.toRegex())
            }
            "Passport" -> {
                // Philippine Passport: Two letters followed by seven numbers
                val regex = "^[A-Za-z]{2}[0-9]{7}$"
                idNumber.matches(regex.toRegex())
            }
            "Driver's License" -> {
                // Driver's License: Typically 12 digits, possibly with letters
                val regex = "^[A-Za-z0-9]{12}$"
                idNumber.matches(regex.toRegex())
            }
            else -> false
        }
    }

    // Function to check if a string is a valid TIN number (9-12 digits)
    private fun isValidTIN(value: String): Boolean {
        val regex = "^[0-9]{9,12}$"  // Regex to match 9 to 12 digits
        return value.matches(regex.toRegex())  // Check if the input matches the regex
    }
    private fun submitData() {


        if (resortName.text.isEmpty() || addressDetails.text.isEmpty() ||
            fullNameOnId.text.isEmpty() || idNumber.text.isEmpty() || tinNumber.text.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedIdType = when (radioGroup.checkedRadioButtonId) {
            R.id.passport -> "Passport"
            R.id.driversLicense -> "Driver's License"
            R.id.nationalID -> "National ID"
            else -> ""
        }

        if (selectedIdType.isEmpty()) {
            Toast.makeText(this, "Please select an ID type", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isValidIdNumber(idNumber.text.toString(), selectedIdType)) {
            Toast.makeText(this, "Invalid ID Number format for $selectedIdType", Toast.LENGTH_SHORT).show()
            return
        }

        // Validate that the TIN Number is a valid 9-12 digit number
        if (!isValidTIN(tinNumber.text.toString())) {
            Toast.makeText(this, "TIN Number must be 9-12 digits", Toast.LENGTH_SHORT).show()
            return
        }

        // Validate if the images are uploaded
        if (profileImageUri == null || validIdUri == null || birUri == null) {
            Toast.makeText(this, "Please upload all required images", Toast.LENGTH_SHORT).show()
            return
        }



        val email = auth.currentUser?.email

        firestore.collection("Users").whereEqualTo("email", email).get().addOnSuccessListener { userDocuments ->
            if (!userDocuments.isEmpty) {
                val userDocument = userDocuments.documents[0]
                val userId = userDocument.id

                val applicantData = hashMapOf(
                    "resortName" to resortName.text.toString(),
                    "addressDetails" to addressDetails.text.toString(),
                    "barangay" to barangaySpinner.selectedItem.toString(),
                    "idType" to selectedIdType,
                    "fullNameOnId" to fullNameOnId.text.toString(),
                    "idNumber" to idNumber.text.toString(),
                    "tinNumber" to tinNumber.text.toString(),
                    "status" to "pending",
                    "email" to email,
                    "ownerUid" to userId
                )

                val applicantDocRef = firestore.collection("applicants").document(userId)
                applicantDocRef.set(applicantData).addOnSuccessListener {
                    Toast.makeText(this, "Applicant details submitted successfully", Toast.LENGTH_SHORT).show()
                    uploadImages(userId)
                }.addOnFailureListener {
                    Toast.makeText(this, "Failed to submit applicant details", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun uploadImages(docId: String) {
        if (profileImageUri != null) {
            uploadImage(profileImageUri!!, "profile_images/$docId.jpg") { url ->
                firestore.collection("applicants").document(docId).update("profileImageUrl", url)
            }
        }
        if (validIdUri != null) {
            uploadImage(validIdUri!!, "valid_ids/$docId.jpg") { url ->
                firestore.collection("applicants").document(docId).update("validIdUrl", url)
            }
        }
        if (birUri != null) {
            uploadImage(birUri!!, "bir_documents/$docId.jpg") { url ->
                firestore.collection("applicants").document(docId).update("birUrl", url)
            }
        }
    }

    private fun uploadImage(imageUri: Uri, path: String, callback: (String) -> Unit) {
        val storageRef = storage.reference.child(path)
        storageRef.putFile(imageUri).addOnSuccessListener {
            storageRef.downloadUrl.addOnSuccessListener { uri -> callback(uri.toString()) }
        }
    }

    companion object {
        private const val REQUEST_CODE_VALID_ID = 1001
        private const val REQUEST_CODE_BIR = 1002
        private const val REQUEST_CODE_PROFILE_IMAGE = 1003
    }
}