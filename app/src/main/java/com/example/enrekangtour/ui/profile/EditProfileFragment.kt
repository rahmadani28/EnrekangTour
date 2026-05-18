package com.example.enrekangtour.ui.profile

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.enrekangtour.R
import com.example.enrekangtour.data.User
import com.example.enrekangtour.databinding.FragmentEditProfileBinding
import com.github.dhaval2404.imagepicker.ImagePicker
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import com.google.firebase.database.getValue
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class EditProfileFragment : Fragment() {

    private var _binding:FragmentEditProfileBinding ?= null
    private val binding get() = _binding!!
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private var currentUsername: String? = null
    private var currentPhone: String? = null
    private var imageUri: Uri? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        val user = auth.currentUser
        val id = user?.uid.toString()
        database = Firebase.database.reference.child("user").child(id)


        val currentEmail = user?.email.toString()
        binding.edEmail.setText(currentEmail)

        database.addListenerForSingleValueEvent(profileListener)

        binding.btnChangePicture.setOnClickListener {
            ImagePicker.with(requireActivity())
//                .galleryOnly()
                .cropSquare()
                .compress(1024)
                .maxResultSize(1080, 1080)
                .createIntent {
                    startForProfileImageResult.launch(it)
                }
        }

        binding.switchEmailPassword.setOnCheckedChangeListener { _, isChecked ->
            with(binding) {
                if (isChecked) {
                    tvEmail.visibility = View.VISIBLE
                    emailEditTextLayout.visibility = View.VISIBLE
                    tvPassword.visibility = View.VISIBLE
                    passwordEditTextLayout.visibility = View.VISIBLE
                } else {
                    tvEmail.visibility = View.GONE
                    emailEditTextLayout.visibility = View.GONE
                    tvPassword.visibility = View.GONE
                    passwordEditTextLayout.visibility = View.GONE
                }
            }
        }

        binding.btnUpdateProfile.setOnClickListener {
            val username = binding.edUsername.text?.toString()?.trim()
            val phone = binding.edPhone.text?.toString()?.trim()
            val email = binding.edEmail.text.toString().trim()
            val password = binding.edPassword.text.toString().trim()

            lifecycleScope.launch {
                try {
                    setLoading(true)

                    // Update Profile Image
                    if (imageUri != null) {
                        val imageUrl = uploadProfileImage(id, imageUri!!)
                        val updatedProfileImg = hashMapOf<String, Any>(
                        "profileImg" to imageUrl)
                        database.updateChildren(updatedProfileImg)
                    }

                    // Update username and phone
                    val usernameAndPhoneUpdates = hashMapOf<String, Any>()
                    if (username != null && username != currentUsername) usernameAndPhoneUpdates["name"] = username
                    if (phone != null && phone != currentPhone) usernameAndPhoneUpdates["phone"] = phone

                    if (usernameAndPhoneUpdates.isNotEmpty()) {
                        database.updateChildren(usernameAndPhoneUpdates).await()
                    }

                    //Update Email and Password
                    if (binding.switchEmailPassword.isChecked) {
                        setLoading(false)
                        updateEmailAndPassword(user, email, currentEmail, password)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error: ${e.message}")
                    Toast.makeText(requireContext(), "Gagal Update Profile", Toast.LENGTH_SHORT).show()
                } finally {
                    if (!binding.switchEmailPassword.isChecked) {
                        setLoading(false)
                    }
                }
            }

//          b  imageUri?.let { uploadProfileImage(id, it) }

//            if (binding.switchEmailPassword.isChecked) {
//                updateUsernameAndPhone(username, currentUsername, phone, currentPhone)
//                updateEmailAndPassword(user, email, currentEmail, password)
//            } else {
//                updateUsernameAndPhone(username, currentUsername, phone, currentPhone)
//            }
        }

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private val startForProfileImageResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            val resultCode = result.resultCode
            val data = result.data

            when (resultCode) {
                Activity.RESULT_OK -> {
                    //Image Uri will not be null for RESULT_OK
                    val fileUri = data?.data!!

                    imageUri = fileUri
                    binding.ivProfile.setImageURI(fileUri)
                }
                ImagePicker.RESULT_ERROR -> {
                    Toast.makeText(requireContext(), ImagePicker.getError(data), Toast.LENGTH_SHORT).show()
                }
                else -> {
                    Toast.makeText(requireContext(), "Task Cancelled", Toast.LENGTH_SHORT).show()
                }
            }
        }

    private suspend fun uploadProfileImage(userId: String, imageUri: Uri): String {
        return suspendCancellableCoroutine { continuation ->
            MediaManager.get().upload(imageUri)
                .option("public_id", "user_$userId")
                .option("overwrite", true)
                .option("invalidate", true)
                .callback(object : UploadCallback {
                    override fun onStart(requestId: String) {
                        Log.d("Cloudinary", "Start")
                    }

                    override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {
                        Log.d("Cloudinary", "Progress")
                    }

                    override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                        val newImageUrl = resultData["secure_url"].toString()
                        continuation.resume(newImageUrl)
//                    val updatedProfileImg = hashMapOf<String, Any>(
//                        "profileImg" to newImageUrl
//                    )
//                    database.updateChildren(updatedProfileImg)
                        Log.d("Cloudinary", "Success")
                    }

                    override fun onError(requestId: String, error: ErrorInfo) {
                        continuation.resumeWithException(Exception(error.description))
                        Log.e("Cloudinary", error.toString())
                    }

                    override fun onReschedule(requestId: String, error: ErrorInfo) { }
                })
                .dispatch()
        }
    }

//    private fun updateUsernameAndPhone(username: String?, currentUsername: String?, phone: String?, currentPhone: String?) {
//        if (username != null && username != currentUsername) {
//            val updatedUsername = hashMapOf<String, Any>(
//                "name" to username
//            )
//            database.updateChildren(updatedUsername)
//        }
//
//        if (phone != null && phone != currentPhone) {
//            val updatedPhoneNumber = hashMapOf<String, Any>(
//                "phone" to phone
//            )
//            database.updateChildren(updatedPhoneNumber)
//        }
//    }

    private fun updateEmailAndPassword(user: FirebaseUser?, newEmail: String, currentEmail: String, newPassword: String) {
        val emailChanged = newEmail.isNotEmpty() && newEmail != currentEmail
        val passwordChanged = newPassword.isNotEmpty()
        if (!emailChanged && !passwordChanged) {
            Log.d(TAG, "Nothing to update")
            return
        }

        val bottomSheet = BottomSheetProfile {
            if (emailChanged) {
                user?.updateEmail(newEmail)?.addOnCompleteListener {
                    if (it.isSuccessful) {
                        val updatedEmail = hashMapOf<String, Any>(
                            "email" to newEmail
                        )
                        database.updateChildren(updatedEmail)
                        Log.d(TAG, "Email updated successfully")
                        if (passwordChanged) {
                            updatePassword(user, newPassword)
                        }
                    } else {
                        Log.d(TAG, "Email updated failed: ", it.exception)
                        Toast.makeText(requireContext(), "Gagal Update email", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                updatePassword(user, newPassword)
            }
        }

        bottomSheet.show(childFragmentManager, "ReAuth")
    }

    private fun updatePassword(user: FirebaseUser?, newPassword: String){
        user?.updatePassword(newPassword)?.addOnCompleteListener {
            if (it.isSuccessful) {
                Log.d(TAG, "Password updated successfully")
            } else {
                Log.d(TAG, "Password updated failed: ", it.exception)
                Toast.makeText(requireContext(), "Gagal Update Password", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val profileListener = object : ValueEventListener  {
        override fun onDataChange(dataSnapshot: DataSnapshot) {
            val profile = dataSnapshot.getValue<User>()

            if (profile != null) {
                currentUsername = profile.name
                currentPhone = profile.phone

                binding.edUsername.setText(currentUsername ?: "")
                binding.edPhone.setText(currentPhone ?: "")

                Glide.with(requireContext())
                    .load(profile.profileImg)
                    .placeholder(R.drawable.account)
                    .into(binding.ivProfile)
            } else {
                Log.w("Firebase", "User data not found at this path.")
            }
        }

        override fun onCancelled(databaseError: DatabaseError) {
            Log.w("Firebase", "loadProfile:onCancelled", databaseError.toException())
        }
    }

    private fun setLoading(isLoading: Boolean) {
        with(binding) {
            if (isLoading) {
                progressBar.visibility = View.VISIBLE
                btnUpdateProfile.isEnabled = false
            } else {
                progressBar.visibility = View.GONE
                btnUpdateProfile.isEnabled = true
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
        database.removeEventListener(profileListener)
    }

    companion object {
        const val TAG = "updateProfile"
    }
}