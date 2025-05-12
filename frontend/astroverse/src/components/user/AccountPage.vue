<script>
import { mapGetters } from "vuex";
import DateFormatMixin from "../../mixins/DateFormatMixin";
import RoleMixin from "../../mixins/UserAccount/RoleMixin";
import Switch from "../../../src/components/ui/switch/Switch.vue";
import PagePagination from "../../components/PagePagination.vue";
import PaginationBeMixin from "../../mixins/PaginationBeMixin";
import {
  getAccountById,
  updateAccount,
  uploadImage,
} from "../../services/accountService";
export default {
  components: {
    Switch,
    PagePagination,
  },
  mixins: [DateFormatMixin, RoleMixin, PaginationBeMixin],
  data() {
    return {
      avatarDefault:
        "https://i.pinimg.com/736x/64/86/4a/64864aa02c87b309d484171413a5b3bd.jpg",
      activeTab: "Hồ sơ",
      tab: "info",
      menu: [
        // 'Hồ sơ' will remain as an internal tab
        { text: "Hồ sơ", icon: "fa-solid fa-user" },
        { text: "Lịch sử giao dịch", icon: "fa-solid fa-receipt" }, // Using a receipt icon
        // { text: 'Đang đọc', icon: 'fa-solid fa-book-open-reader', routePath: '/historys' },
        { text: "Đã đọc", icon: "fa-solid fa-book", routePath: "/historys" }, // Path for history
        { text: "Yêu thích", icon: "fa-solid fa-heart", routePath: "/follows" }, // Path for follows
      ],

      genres: ["Tiên Hiệp", "Kiếm Hiệp", "Ngôn Tình", "Đô Thị"],

      planets: [
        { name: "Mercury", icon: "/mercury.png", font: "font-macondo" },
        { name: "Venus", icon: "/venus.png", font: "font-vampiro" },
        { name: "Earth", icon: "/planet-earth.png", font: "font-barlow" },
        { name: "Mars", icon: "/mars.png", font: "font-majorMono" },
        {
          name: "Jupiter",
          icon: "/jupiter.png",
          font: "font-jimNightshade",
        },
        { name: "Saturn", icon: "/saturn.png", font: "font-sail" },
        { name: "Uranus", icon: "/uranus.png", font: "font-uncial" },
        { name: "Neptune", icon: "/neptune.png", font: "font-newRocker" },
        { name: "Sun", icon: "/sun.png", font: "font-sankofa" },
      ],

      showEditModal: false,

      settings: {
        email: true,
        comment: false,
        system: true,
        darkMode: false,
        twoFactor: false,
      },
      // --- NEW State ---
      profileData: null, // Holds the detailed profile from API
      isLoadingProfile: false,
      profileError: null,
      isSavingProfile: false, // Loading state for the save button
      // --- NEW Avatar Upload State ---
      isUploadingAvatar: false,
      avatarUploadError: null,
      newAvatarPreviewUrl: null, // For local preview before saving
      // --- End NEW Avatar Upload State ---
      // Holds the data being edited in the modal
      editableProfileData: {
        alias: "",
        username: "", // Usually not editable, but included for structure
        email: "", // Usually not editable
        phone: "",
        // address parts needed for API update
        city: "",
        country: "",
        gender: "UNIDENTIFIED",
        // Keep other fields needed by updateAccount API
        accountId: "",
        avatarPath: null, // Add fields if you allow editing them
        backgroundPath: null,
        birthDate: null, // Consider how to handle date input if editable
        facebookLink: null,
        twitterLink: null,
        instagramLink: null,
        threadLink: null,
      },
      // --- End NEW State ---
    };
  },

  computed: {
    ...mapGetters(["user"]),
    userIdForApi() {
      return this.profileData?.accountId || this.user?.accountId;
    },
    displayProfile() {
      if (!this.profileData) return null; // Return null if data not loaded

      const city = this.profileData.city || "";
      const country = this.profileData.country || "";
      const displayAddress =
        city && country
          ? `${city}, ${country}`
          : city || country || "Chưa cung cấp";

      return {
        ...this.profileData, // Spread all fetched data
        displayAddress: displayAddress, // Add the formatted address
        avatar: this.profileData.avatarPath || this.avatarDefault, // Use default if no avatar
      };
    },
    editForm() {
      // Keep existing computed
      // Add null checks for safety
      const city = this.user?.city || "";
      const country = this.user?.country || "";
      const address =
        city && country ? `${city}, ${country}` : city || country || "";

      return {
        alias: this.user?.alias || "",
        username: this.user?.username || "",
        email: this.user?.email || "",
        phone: this.user?.phone || "",
        address: address, // Use the constructed address
        gender: this.user?.gender || "UNIDENTIFIED",
      };
    },
    // This computed property helps determine the active menu item based on the current route
    // This is an enhancement to keep the sidebar highlighting correct after navigation
    currentRouteText() {
      const path = this.$route.path;
      const username = this.user?.username; // Optional chaining in case user is null
      if (!username) return null;

      // Check against the defined menu routePaths
      if (path === `/historys/${username}`) {
        const foundItem = this.menu.find(
          (item) => item.routePath && path.startsWith(item.routePath)
        );
        return foundItem ? foundItem.text : "Hồ sơ"; // Default to 'Hồ sơ' if no matching routePath found
      } else if (path === `/follows/${username}`) {
        return "Yêu thích";
      } else if (path.startsWith("/profile")) {
        // If the current route is the profile page itself, default to 'Hồ sơ' or the currently selected tab
        return this.activeTab; // Use the internal activeTab state
      }

      return "Hồ sơ"; // Default state if route doesn't match
    },
    displayGender() {
      // Return default if profile or gender is not loaded yet
      if (!this.displayProfile?.gender) {
        return "Chưa cung cấp";
      }

      const genderCode = this.displayProfile.gender.toUpperCase(); // Ensure case-insensitivity

      switch (genderCode) {
        case "FEMALE":
          return "Nữ";
        case "MALE":
          return "Nam";
        case "UNIDENTIFIED":
        default: // Catch UNIDENTIFIED and any unexpected values
          return "Chưa cung cấp";
      }
    },
    profileAvatar() {
      return this.displayProfile?.avatarPath || this.avatarDefault;
    },
  },

  methods: {
    async fetchUserProfile() {
      if (!this.user?.accountId) {
        // Check initial user ID from Vuex
        console.log("User ID not available yet for fetching profile.");
        this.profileError = "Không thể tải thông tin người dùng (thiếu ID).";
        return;
      }
      console.log("Fetching profile for ID:", this.user.accountId);
      this.isLoadingProfile = true;
      this.profileError = null;
      this.profileData = null; // Clear previous data
      try {
        const data = await getAccountById(this.user.accountId);
        this.profileData = data.payload;
        console.log("Profile data fetched:", this.profileData);

        // Optionally update Vuex store if needed, although profileData is now the primary source
        // this.$store.dispatch('updateDetailedUser', data); // Example action
      } catch (error) {
        console.error("Error fetching profile:", error);
        this.profileError = error.message || "Lỗi tải thông tin hồ sơ.";
      } finally {
        this.isLoadingProfile = false;
      }
                // Optionally update Vuex store if needed, although profileData is now the primary source
                // this.$store.dispatch('updateDetailedUser', data); // Example action

            // } catch (error) {
            //     console.error("Error fetching profile:", error);
            //     this.profileError = error.message || "Lỗi tải thông tin hồ sơ.";
            // } finally {
            //     this.isLoadingProfile = false;
            // }
        },
        openEditModal() {
            if (!this.profileData) return; // Don't open if no data

            // Reset upload state when opening modal
            this.isUploadingAvatar = false;
            this.avatarUploadError = null;
            if (this.newAvatarPreviewUrl) {
                URL.revokeObjectURL(this.newAvatarPreviewUrl); // Clean up previous preview if modal was closed without saving
            }
            this.newAvatarPreviewUrl = null;
            this.editableProfileData = {
                // Use structuredClone for a deep copy if needed, otherwise spread is fine for shallow
                // ...JSON.parse(JSON.stringify(this.profileData)), // Deep copy alternative
                ...this.profileData, // Shallow copy, careful with nested objects if any are modified
                // Ensure all fields potentially needed by updateAccount are present
                alias: this.profileData.alias || '',
                username: this.profileData.username || '',
                email: this.profileData.email || '', // Still include, though disabled
                phone: this.profileData.phone || '',
                city: this.profileData.city || '',
                country: this.profileData.country || '',
                gender: this.profileData.gender || 'UNIDENTIFIED',
                accountId: this.profileData.accountId, // Crucial for the update call
                // Add other fields if they are part of the profileData and updateAccount payload
                address: this.profileData.address,
                birthDate: this.profileData.birthDate, // Handle date formatting if needed
                avatarPath: this.profileData.avatarPath,
                backgroundPath: this.profileData.backgroundPath,
                facebookLink: this.profileData.facebookLink,
                twitterLink: this.profileData.twitterLink,
                instagramLink: this.profileData.instagramLink,
                threadLink: this.profileData.threadLink,
            };
            this.showEditModal = true;
        },
                // Add a method to properly close the modal and clean up
                closeEditModal() {
             this.showEditModal = false;
             // Clean up preview URL if the modal is closed without saving
             if (this.newAvatarPreviewUrl) {
                 URL.revokeObjectURL(this.newAvatarPreviewUrl);
                 this.newAvatarPreviewUrl = null;
             }
         },
        async saveChanges() {
            if (!this.editableProfileData.accountId) {
                console.log("Không tìm thấy ID người dùng để cập nhật.");
                return;
            }

            this.isSavingProfile = true;
            // Prepare the data payload for the API
            // Make sure this object structure matches what `updateAccount` expects
            const updatePayload = {
                accountId: this.editableProfileData.accountId,
                alias: this.editableProfileData.alias,
                username: this.editableProfileData.username, 
                email: this.editableProfileData.email,      
                phone: this.editableProfileData.phone || null, // Send null if empty
                city: this.editableProfileData.city || null,
                country: this.editableProfileData.country || null,
                gender: this.editableProfileData.gender,
                // Include other fields from editableProfileData if the API updates them
                address: this.editableProfileData.address,
                birthDate: this.editableProfileData.birthDate, // Ensure format is correct (e.g., ISO string)
                avatarPath: this.editableProfileData.avatarPath,
                uploadAvatarPath : this.editableProfileData.avatarPath,
                backgroundPath: this.editableProfileData.backgroundPath,
                facebookLink: this.editableProfileData.facebookLink,
                twitterLink: this.editableProfileData.twitterLink,
                instagramLink: this.editableProfileData.instagramLink,
                threadLink: this.editableProfileData.threadLink,
                // Remove fields not intended for update (like roles, password etc.)
            };

            // Clean up payload: remove null/undefined values if the backend prefers omitted fields
            Object.keys(updatePayload).forEach(key => {
                if (updatePayload[key] === undefined) {
                    delete updatePayload[key];
                }
                // Optional: delete if null if backend prefers omitted over null
                // if (updatePayload[key] === null) {
                //    delete updatePayload[key];
                // }
            });


            console.log("Saving changes with payload:", updatePayload);

            try {
                const updatedData = await updateAccount(updatePayload);
                console.log("Cập nhật thông tin thành công!");
                this.showEditModal = false;
                this.profileData = { ...this.profileData, ...updatedData };
                // this.$store.dispatch('updateDetailedUser', this.profileData);

                await this.fetchUserProfile();

            } catch (error) {
                console.error("Error updating profile:", error);
                console.log(error.message || "Lỗi cập nhật hồ sơ. Vui lòng thử lại.");
                // Keep modal open on error
            } finally {
                this.isSavingProfile = false;
                window.location.reload(); // Reload the page to reflect changes
            }
        },

        getRoleIcon(roleName) {
            switch (roleName.toUpperCase()) {
                case 'ADMIN':
                    return 'fas fa-user-shield';
                case 'MODERATOR':
                    return 'fas fa-gavel';
                case 'AUTHOR':
                    return 'fas fa-pen-nib';
                case 'PREMIUM':
                    return 'fas fa-crown';
                case 'STANDARD':
                    return 'fas fa-star';
                case 'USER':
                default:
                    return 'fas fa-user';
            }
        },

        getRoleColor(roleName) {
            switch (roleName.toUpperCase()) {
                case 'ADMIN':
                    return 'bg-red-100 text-red-800';
                case 'MODERATOR':
                    return 'bg-yellow-100 text-yellow-800';
                case 'AUTHOR':
                    return 'bg-green-100 text-green-800';
                case 'PREMIUM':
                    return 'bg-blue-100 text-blue-800';
                case 'STANDARD':
                    return 'bg-purple-100 text-purple-800';
                case 'USER':
                default:
                    return 'bg-gray-100 text-gray-800';
            }
        },

        // New method to handle menu item clicks
        handleMenuItemClick(item) {
            // Always update activeTab for styling
            this.activeTab = item.text;

            // Handle navigation for items with routePath
            if (item.routePath && this.user && this.user.username) {
                const targetPath = `${item.routePath}/${this.user.username}`;
                // Avoid redundant navigation if already on the target path
                if (this.$route.path !== targetPath) {
                    this.$router.push(targetPath);
                }
            }
            // Handle internal state changes for items without routePath
            else if (item.text === 'Hồ sơ') {
                this.tab = 'info'; // Set the default sub-tab for 'Hồ sơ'
                // Ensure we are on the profile route if somehow navigated away from it
                // while trying to view profile sections internally.
                // if (!this.$route.path.startsWith('/profile')) {
                //     this.$router.push(`/profile/${this.user.username}`);
                // }
            }
            else if (item.text === 'Lịch sử giao dịch') {
                // No navigation needed, activeTab is already set.
                // Just ensure we are on the profile route.
                // if (!this.$route.path.startsWith('/profile')) {
                //     this.$router.push(`/profile/${this.user.username}`);
                // }
                // We don't need to set the 'tab' state here as 'tab' is only for Info/Settings
            }
        },

        logout() {
            // Clear user-related data (e.g., tokens, Vuex state)
            this.$store.commit('LOGOUT'); // Clear user state in Vuex (if applicable)

            // Redirect to the home page
            this.$router.push('/home');
        },

        // Helper to format amount (example)
        formatCurrency(amount) {
            if (amount === null || amount === undefined) return '';
            return amount.toLocaleString('vi-VN', { style: 'currency', currency: 'VND' });
        },

        formatCurrencyStar(amount) {
            if (amount === null || amount === undefined) return '';
            return `${amount.toLocaleString('vi-VN')} ⭐`;
        },

        // Helper for transaction type labels
        getTransactionTypeLabel(type) {
            switch (type) {
                case 'DEPOSIT': return 'Nạp tiền';
                case 'WITHDRAWAL': return 'Rút tiền';
                case 'TRANSFER': return 'Thanh toán';
                case 'REFUND': return 'Hoàn tiền';
                case 'TRANSFER_IN': return 'Nhận tiền';
                case 'TRANSFER_OUT': return 'Chuyển tiền';
                default: return type;
            }
        },

        // Helper for status badges
        getStatusClass(status) {
            switch (status?.toUpperCase()) { // Add null check
                case 'SUCCESS': return 'bg-green-100 text-green-800';
                case 'PENDING': return 'bg-yellow-100 text-yellow-800';
                case 'FAILED': return 'bg-red-100 text-red-800';
                case 'CANCELLED': return 'bg-gray-100 text-gray-800';
                default: return 'bg-gray-100 text-gray-500';
            }
        },
        getStatusLabel(status) {
            switch (status?.toUpperCase()) { // Add null check
                case 'SUCCESS': return 'Thành công';
                case 'PENDING': return 'Đang chờ';
                case 'FAILED': return 'Thất bại';
                case 'CANCELLED': return 'Đã hủy';
                default: return 'Không rõ';
            }
        },
        // --- Avatar Upload Methods ---
        triggerAvatarUpload() {
            this.avatarUploadError = null; // Clear previous error
            this.$refs.avatarInput.click(); // Programmatically click the hidden file input
        },

        handleAvatarSelected(event) {
            const file = event.target.files[0];
            if (!file) {
                return;
            }

            // Basic Validation (Example)
            const allowedTypes = ['image/png', 'image/jpeg', 'image/gif', 'image/webp'];
            if (!allowedTypes.includes(file.type)) {
                this.avatarUploadError = 'Loại tệp không hợp lệ. Chỉ chấp nhận PNG, JPG, GIF, WEBP.';
                console.log(this.avatarUploadError);
                this.$refs.avatarInput.value = ''; // Clear the input
                return;
            }
            const maxSizeInMB = 5; // Example: 5MB limit
            if (file.size > maxSizeInMB * 1024 * 1024) {
                 this.avatarUploadError = `Kích thước tệp quá lớn. Tối đa ${maxSizeInMB}MB.`;
                 console.log(this.avatarUploadError);
                 this.$refs.avatarInput.value = ''; // Clear the input
                 return;
             }

            // Create local preview URL
            if (this.newAvatarPreviewUrl) {
                URL.revokeObjectURL(this.newAvatarPreviewUrl); // Revoke old preview URL if exists
            }
            this.newAvatarPreviewUrl = URL.createObjectURL(file);

            // Start the actual upload process
            this.uploadSelectedAvatar(file);

             // Clear the file input value after selection to allow re-selecting the same file
             event.target.value = '';
        },

        async uploadSelectedAvatar(file) {
            this.isUploadingAvatar = true;
            this.avatarUploadError = null;

            const formData = new FormData();
            formData.append('file', file); // Key 'file' must match backend expectation

            try {
                console.log("Uploading avatar...");
                const response = await uploadImage(formData);

                if (response && response.payload) {
                    console.log("Upload successful, URL:", response.payload);
                    // Update the editable data's avatarPath - this will be saved later
                    this.editableProfileData.avatarPath = response.payload;
                    console.log("Tải ảnh lên thành công!");

                    // Optional: Clear the local preview URL now that we have the real one
                    // if (this.newAvatarPreviewUrl) {
                    //    URL.revokeObjectURL(this.newAvatarPreviewUrl);
                    //    this.newAvatarPreviewUrl = null;
                    // }

                } else {
                    // Handle cases where upload seems successful but payload is missing
                    throw new Error("Phản hồi tải lên không hợp lệ.");
                }

            } catch (error) {
                console.error("Avatar upload failed:", error);
                this.avatarUploadError = error.message || "Lỗi tải ảnh lên. Vui lòng thử lại.";
                console.log(this.avatarUploadError);
                // Optionally clear preview on error
                // if (this.newAvatarPreviewUrl) {
                //     URL.revokeObjectURL(this.newAvatarPreviewUrl);
                //     this.newAvatarPreviewUrl = null;
                // }
                // Reset avatar path in editable data if upload fails? Maybe not, let user retry.
            } finally {
                this.isUploadingAvatar = false;
            }
        },
        // --- End Avatar Upload Methods ---
    },
    openEditModal() {
      if (!this.profileData) return; // Don't open if no data

      // Reset upload state when opening modal
      this.isUploadingAvatar = false;
      this.avatarUploadError = null;
      if (this.newAvatarPreviewUrl) {
        URL.revokeObjectURL(this.newAvatarPreviewUrl); // Clean up previous preview if modal was closed without saving
      }
      this.newAvatarPreviewUrl = null;
      this.editableProfileData = {
        // Use structuredClone for a deep copy if needed, otherwise spread is fine for shallow
        // ...JSON.parse(JSON.stringify(this.profileData)), // Deep copy alternative
        ...this.profileData, // Shallow copy, careful with nested objects if any are modified
        // Ensure all fields potentially needed by updateAccount are present
        alias: this.profileData.alias || "",
        username: this.profileData.username || "",
        email: this.profileData.email || "", // Still include, though disabled
        phone: this.profileData.phone || "",
        city: this.profileData.city || "",
        country: this.profileData.country || "",
        gender: this.profileData.gender || "UNIDENTIFIED",
        accountId: this.profileData.accountId, // Crucial for the update call
        // Add other fields if they are part of the profileData and updateAccount payload
        address: this.profileData.address,
        birthDate: this.profileData.birthDate, // Handle date formatting if needed
        avatarPath: this.profileData.avatarPath,
        backgroundPath: this.profileData.backgroundPath,
        facebookLink: this.profileData.facebookLink,
        twitterLink: this.profileData.twitterLink,
        instagramLink: this.profileData.instagramLink,
        threadLink: this.profileData.threadLink,
      };
      this.showEditModal = true;
    },
    // Add a method to properly close the modal and clean up
    closeEditModal() {
      this.showEditModal = false;
      // Clean up preview URL if the modal is closed without saving
      if (this.newAvatarPreviewUrl) {
        URL.revokeObjectURL(this.newAvatarPreviewUrl);
        this.newAvatarPreviewUrl = null;
      }
    },
    async saveChanges() {
      if (!this.editableProfileData.accountId) {
        console.log("Không tìm thấy ID người dùng để cập nhật.");
        return;
      }

      this.isSavingProfile = true;
      // Prepare the data payload for the API
      // Make sure this object structure matches what `updateAccount` expects
      const updatePayload = {
        accountId: this.editableProfileData.accountId,
        alias: this.editableProfileData.alias,
        username: this.editableProfileData.username,
        email: this.editableProfileData.email,
        phone: this.editableProfileData.phone || null, // Send null if empty
        city: this.editableProfileData.city || null,
        country: this.editableProfileData.country || null,
        gender: this.editableProfileData.gender,
        // Include other fields from editableProfileData if the API updates them
        address: this.editableProfileData.address,
        birthDate: this.editableProfileData.birthDate, // Ensure format is correct (e.g., ISO string)
        avatarPath: this.editableProfileData.avatarPath,
        uploadAvatarPath: this.editableProfileData.avatarPath,
        backgroundPath: this.editableProfileData.backgroundPath,
        facebookLink: this.editableProfileData.facebookLink,
        twitterLink: this.editableProfileData.twitterLink,
        instagramLink: this.editableProfileData.instagramLink,
        threadLink: this.editableProfileData.threadLink,
        // Remove fields not intended for update (like roles, password etc.)
      };

      // Clean up payload: remove null/undefined values if the backend prefers omitted fields
      Object.keys(updatePayload).forEach((key) => {
        if (updatePayload[key] === undefined) {
          delete updatePayload[key];
        }
        // Optional: delete if null if backend prefers omitted over null
        // if (updatePayload[key] === null) {
        //    delete updatePayload[key];
        // }
      });

      console.log("Saving changes with payload:", updatePayload);

      try {
        const updatedData = await updateAccount(updatePayload);
        console.log("Cập nhật thông tin thành công!");
        this.showEditModal = false;
        this.profileData = { ...this.profileData, ...updatedData };
        // this.$store.dispatch('updateDetailedUser', this.profileData);

        await this.fetchUserProfile();
      } catch (error) {
        console.error("Error updating profile:", error);
        console.log(error.message || "Lỗi cập nhật hồ sơ. Vui lòng thử lại.");
        // Keep modal open on error
      } finally {
        this.isSavingProfile = false;
      }
    },

    getRoleIcon(roleName) {
      switch (roleName.toUpperCase()) {
        case "ADMIN":
          return "fas fa-user-shield";
        case "MODERATOR":
          return "fas fa-gavel";
        case "AUTHOR":
          return "fas fa-pen-nib";
        case "PREMIUM":
          return "fas fa-crown";
        case "STANDARD":
          return "fas fa-star";
        case "USER":
        default:
          return "fas fa-user";
      }
    },

    getRoleColor(roleName) {
      switch (roleName.toUpperCase()) {
        case "ADMIN":
          return "bg-red-100 text-red-800";
        case "MODERATOR":
          return "bg-yellow-100 text-yellow-800";
        case "AUTHOR":
          return "bg-green-100 text-green-800";
        case "PREMIUM":
          return "bg-blue-100 text-blue-800";
        case "STANDARD":
          return "bg-purple-100 text-purple-800";
        case "USER":
        default:
          return "bg-gray-100 text-gray-800";
      }
    },

    // New method to handle menu item clicks
    handleMenuItemClick(item) {
      // Always update activeTab for styling
      this.activeTab = item.text;

      // Handle navigation for items with routePath
      if (item.routePath && this.user && this.user.username) {
        const targetPath = `${item.routePath}/${this.user.username}`;
        // Avoid redundant navigation if already on the target path
        if (this.$route.path !== targetPath) {
          this.$router.push(targetPath);
        }
      }
      // Handle internal state changes for items without routePath
      else if (item.text === "Hồ sơ") {
        this.tab = "info"; // Set the default sub-tab for 'Hồ sơ'
        // Ensure we are on the profile route if somehow navigated away from it
        // while trying to view profile sections internally.
        // if (!this.$route.path.startsWith('/profile')) {
        //     this.$router.push(`/profile/${this.user.username}`);
        // }
      } else if (item.text === "Lịch sử giao dịch") {
        // No navigation needed, activeTab is already set.
        // Just ensure we are on the profile route.
        // if (!this.$route.path.startsWith('/profile')) {
        //     this.$router.push(`/profile/${this.user.username}`);
        // }
        // We don't need to set the 'tab' state here as 'tab' is only for Info/Settings
      }
    },

    logout() {
      // Clear user-related data (e.g., tokens, Vuex state)
      this.$store.commit("LOGOUT"); // Clear user state in Vuex (if applicable)

      // Redirect to the home page
      this.$router.push("/home");
    },

    // Helper to format amount (example)
    formatCurrency(amount) {
      if (amount === null || amount === undefined) return "";
      return amount.toLocaleString("vi-VN", {
        style: "currency",
        currency: "VND",
      });
    },

    // Helper for transaction type labels
    getTransactionTypeLabel(type) {
      switch (type) {
        case "DEPOSIT":
          return "Nạp tiền";
        case "WITHDRAWAL":
          return "Rút tiền";
        case "PURCHASE":
          return "Thanh toán";
        case "REFUND":
          return "Hoàn tiền";
        case "TRANSFER_IN":
          return "Nhận tiền";
        case "TRANSFER_OUT":
          return "Chuyển tiền";
        default:
          return type;
      }
    },

    // Helper for status badges
    getStatusClass(status) {
      switch (
        status?.toUpperCase() // Add null check
      ) {
        case "SUCCESS":
          return "bg-green-100 text-green-800";
        case "PENDING":
          return "bg-yellow-100 text-yellow-800";
        case "FAILED":
          return "bg-red-100 text-red-800";
        case "CANCELLED":
          return "bg-gray-100 text-gray-800";
        default:
          return "bg-gray-100 text-gray-500";
      }
    },
    getStatusLabel(status) {
      switch (
        status?.toUpperCase() // Add null check
      ) {
        case "SUCCESS":
          return "Thành công";
        case "PENDING":
          return "Đang chờ";
        case "FAILED":
          return "Thất bại";
        case "CANCELLED":
          return "Đã hủy";
        default:
          return "Không rõ";
      }
    },
    // --- Avatar Upload Methods ---
    triggerAvatarUpload() {
      this.avatarUploadError = null; // Clear previous error
      this.$refs.avatarInput.click(); // Programmatically click the hidden file input
    },

    handleAvatarSelected(event) {
      const file = event.target.files[0];
      if (!file) {
        return;
      }

      // Basic Validation (Example)
      const allowedTypes = [
        "image/png",
        "image/jpeg",
        "image/gif",
        "image/webp",
      ];
      if (!allowedTypes.includes(file.type)) {
        this.avatarUploadError =
          "Loại tệp không hợp lệ. Chỉ chấp nhận PNG, JPG, GIF, WEBP.";
        console.log(this.avatarUploadError);
        this.$refs.avatarInput.value = ""; // Clear the input
        return;
      }
      const maxSizeInMB = 5; // Example: 5MB limit
      if (file.size > maxSizeInMB * 1024 * 1024) {
        this.avatarUploadError = `Kích thước tệp quá lớn. Tối đa ${maxSizeInMB}MB.`;
        console.log(this.avatarUploadError);
        this.$refs.avatarInput.value = ""; // Clear the input
        return;
      }

      // Create local preview URL
      if (this.newAvatarPreviewUrl) {
        URL.revokeObjectURL(this.newAvatarPreviewUrl); // Revoke old preview URL if exists
      }
      this.newAvatarPreviewUrl = URL.createObjectURL(file);

      // Start the actual upload process
      this.uploadSelectedAvatar(file);

      // Clear the file input value after selection to allow re-selecting the same file
      event.target.value = "";
    },

    async uploadSelectedAvatar(file) {
      this.isUploadingAvatar = true;
      this.avatarUploadError = null;

      const formData = new FormData();
      formData.append("file", file); // Key 'file' must match backend expectation

      try {
        console.log("Uploading avatar...");
        const response = await uploadImage(formData);

        if (response && response.payload) {
          console.log("Upload successful, URL:", response.payload);
          // Update the editable data's avatarPath - this will be saved later
          this.editableProfileData.avatarPath = response.payload;
          console.log("Tải ảnh lên thành công!");

          // Optional: Clear the local preview URL now that we have the real one
          // if (this.newAvatarPreviewUrl) {
          //    URL.revokeObjectURL(this.newAvatarPreviewUrl);
          //    this.newAvatarPreviewUrl = null;
          // }
        } else {
          // Handle cases where upload seems successful but payload is missing
          throw new Error("Phản hồi tải lên không hợp lệ.");
        }
      } catch (error) {
        console.error("Avatar upload failed:", error);
        this.avatarUploadError =
          error.message || "Lỗi tải ảnh lên. Vui lòng thử lại.";
        console.log(this.avatarUploadError);
        // Optionally clear preview on error
        // if (this.newAvatarPreviewUrl) {
        //     URL.revokeObjectURL(this.newAvatarPreviewUrl);
        //     this.newAvatarPreviewUrl = null;
        // }
        // Reset avatar path in editable data if upload fails? Maybe not, let user retry.
      } finally {
        this.isUploadingAvatar = false;
      }
    },
    // --- End Avatar Upload Methods ---
  },

  watch: {
    user: {
      immediate: true,
      deep: true, // Watch for changes inside the user object if needed
      handler(newUser, oldUser) {
        if (
          newUser?.accountId &&
          (!this.profileData ||
            newUser.accountId !== this.profileData.accountId)
        ) {
          console.log(
            "User object changed or became available, fetching profile..."
          );
          this.fetchUserProfile();
        } else if (!newUser) {
          // User logged out
          this.profileData = null;
          this.profileError = null;
          if (
            this.$route.path.startsWith("/profile") ||
            this.$route.path.startsWith("/historys") ||
            this.$route.path.startsWith("/follows")
          ) {
            this.$router.push("/home");
          }
        }
      },
    },
    // Watch the route to keep the sidebar highlighting correct when navigating programmatically
    // or by using browser back/forward buttons
    $route: {
      immediate: true,
      handler(newRoute) {
        const username = this.user?.username;
        if (!username) return; // Don't run if user isn't loaded yet

        const matchedItem = this.menu.find(
          (item) => item.routePath && newRoute.path.startsWith(item.routePath)
        );

        if (matchedItem) {
          // If current route matches a menu item with navigation (Đã đọc, Yêu thích)
          this.activeTab = matchedItem.text;
        } else if (newRoute.path.startsWith("/profile")) {
          const profileInternalTabs = ["Hồ sơ", "Lịch sử giao dịch"];
          if (!profileInternalTabs.includes(this.activeTab)) {
            this.activeTab = "Hồ sơ";
            this.tab = "info"; // Reset internal tab too
          }
        } else {
          this.activeTab = "Hồ sơ"; // Option: Default highlight
        }
      },
    },
    // --- NEW WATCHER for activeTab ---
    activeTab(newTab, oldTab) {
      if (newTab === "Lịch sử giao dịch" && this.userIdForApi) {
        if (
          !this.pagination.userTransactions.items.length ||
          this.pagination.userTransactions.error
        ) {
          this.fetchUserTransactionData();
        }
      }
    },
    // Watch userIdForApi in case the user logs in while on the profile page
    userIdForApi(newId, oldId) {
      if (newId && this.activeTab === "Lịch sử giao dịch") {
        // Trigger fetch via mixin if ID becomes available
        this.fetchUserTransactionData();
      }
    },

    // --- END NEW WATCHER ---
  },
  beforeUnmount() {
    // Clean up preview URL when component is destroyed
    if (this.newAvatarPreviewUrl) {
      URL.revokeObjectURL(this.newAvatarPreviewUrl);
    }
  },
  mounted() {
    console.log("Profile Component Mounted. User data:", this.user);
    // Initial fetch if starting on the transaction tab
    if (this.activeTab === "Lịch sử giao dịch" && this.userIdForApi) {
      // --- Call the MIXIN's method ---
      this.fetchUserTransactionData();
    }
  },
};
</script>

<template>
  <div class="flex bg-sky-50 min-h-screen mt-28">
    <!-- Corrected bg-sky-50 -->

    <!-- Sidebar (Always Visible) -->
    <aside
      class="mt-8 w-64 h-fit bg-white rounded-xl shadow-md p-6 flex-shrink-0"
    >
      <h2 class="text-lg font-semibold mb-6">Quản lý tài khoản</h2>
      <ul class="space-y-2">
        <li v-for="item in menu" :key="item.text">
          <button
            @click="handleMenuItemClick(item)"
            class="flex items-center w-full px-4 py-2 rounded-lg transition duration-200 text-left"
            :class="
              activeTab === item.text
                ? 'bg-blue-600 text-white font-medium shadow-md'
                : 'text-gray-700 hover:bg-gray-100'
            "
          >
            <i :class="item.icon" class="w-5 text-center"></i>
            <span class="ml-3">{{ item.text }}</span>
          </button>
        </li>
      </ul>
      <hr class="my-6 border-gray-200" />
      <button
        @click="logout"
        class="flex items-center gap-2 text-red-500 hover:text-red-600 px-4 py-2 rounded-md w-full hover:bg-red-100 transition text-left"
      >
        <i class="fa-solid fa-arrow-right-from-bracket w-5 text-center"></i>
        <span>Đăng xuất</span>
      </button>
    </aside>

    <!-- Main Content Area -->
    <main class="flex-1 p-8 overflow-x-hidden">
      <!-- Check if user data is loaded -->
      <div v-if="displayProfile" class="content-container">
        <!-- ================================================== -->
        <!-- Section: Content specific to 'Hồ sơ' Tab          -->
        <!-- ================================================== -->
        <div v-if="activeTab === 'Hồ sơ'">
          <!-- Plan Levels -->
          <div class="flex space-x-4 gap-5 mb-6 items-center justify-center">
            <div
              v-for="planet in planets"
              :key="planet.name"
              class="flex flex-col gap-3 items-center"
            >
              <div
                :class="
                  user &&
                  user.level &&
                  user.level.toLowerCase() === planet.name.toLowerCase()
                    ? 'border border-black p-4 rounded-full'
                    : ''
                "
              >
                <img :src="planet.icon" alt="planet icon" class="h-14 w-14" />
              </div>
              <span :class="planet.font" class="text-xl">{{
                planet.name
              }}</span>
            </div>
          </div>

          <!-- Description -->
          <div class="flex gap-2">
            <!-- Image for feather pen -->
            <img
              src="/feather-pen.png"
              alt="Feather Pen Icon"
              class="h-10 w-10 text-gray-500"
            />

            <!-- Description Text -->
            <p class="mb-6 text-gray-600 font-barlow text-xl">
              Chúng tôi cung cấp hệ thống tài khoản theo cấp độ với 9 cấp bậc,
              mỗi cấp độ tương ứng với một hành tinh trong Hệ Mặt Trời. Các cấp
              độ này biểu trưng cho quyền lợi, đặc quyền và mức độ ưu đãi tăng
              dần cho người dùng. Để xem thông tin chi tiết vui lòng ấn vào
              <a href="#" class="text-blue-500 underline">đây</a>.
            </p>
          </div>

          <div class="bg-white rounded-xl shadow-md p-4 md:p-6">
            <div
              class="flex flex-col md:flex-row items-center justify-between bg-white p-3 rounded-xl shadow-sm mb-6 gap-4"
            >
              <div class="flex items-center gap-4 w-full md:w-auto">
                <div class="w-16 h-16 md:w-20 md:h-20 ...">
                  <!-- Use displayProfile.avatar which includes default -->
                  <img
                    :src="displayProfile.avatar"
                    alt="User Avatar"
                    class="w-full h-full rounded-full object-cover"
                  />
                </div>
                <div>
                  <h1 class="text-xl md:text-2xl font-bold text-gray-800">
                    {{ displayProfile.alias }}
                  </h1>
                  <p class="text-gray-500 text-sm md:text-base">
                    @{{ displayProfile.username }}
                  </p>
                </div>
              </div>
              <div class="w-full md:w-auto flex justify-end md:justify-start">
                <!-- Use new method to open modal -->
                <button @click="openEditModal" class="...">
                  <i class="fa-solid fa-pen-to-square"></i>
                  <span class="font-medium">Chỉnh sửa</span>
                </button>
              </div>
            </div>

            <!-- Edit Modal (Placed here, only shown when showEditModal is true) -->
            <div
              v-if="showEditModal"
              class="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50 backdrop-blur-sm p-4"
            >
              <div
                class="bg-white rounded-lg shadow-lg w-full max-w-xl max-h-[90vh] overflow-y-auto p-6 relative animate-fade-in"
              >
                <button
                  @click="showEditModal = false"
                  class="absolute top-3 right-3 text-gray-500 hover:text-gray-800 z-10"
                >
                  <i class="fa-solid fa-xmark text-2xl"></i>
                </button>
                <h2 class="text-2xl font-bold mb-1">
                  Chỉnh sửa thông tin cá nhân
                </h2>
                <p class="text-sm text-gray-500 mb-6">
                  Cập nhật thông tin cá nhân của bạn ở đây. Nhấn lưu khi hoàn
                  thành.
                </p>
                <!-- === Avatar Upload Section === -->
                <div class="mb-6 flex flex-col items-center">
                  <div class="relative w-24 h-24 mb-3">
                    <!-- Avatar Preview -->
                    <img
                      :src="
                        newAvatarPreviewUrl ||
                        editableProfileData.avatarPath ||
                        avatarDefault
                      "
                      alt="Avatar Preview"
                      class="w-full h-full rounded-full object-cover border-2 border-gray-300 shadow-sm"
                      :class="{ 'opacity-50': isUploadingAvatar }"
                    />
                    <!-- Loading Spinner -->
                    <div
                      v-if="isUploadingAvatar"
                      class="absolute inset-0 flex items-center justify-center bg-black bg-opacity-30 rounded-full"
                    >
                      <i class="fas fa-spinner fa-spin text-white text-2xl"></i>
                    </div>
                  </div>
                  <!-- Change Button -->
                  <button
                    type="button"
                    @click="triggerAvatarUpload"
                    :disabled="isUploadingAvatar"
                    class="px-3 py-1 text-sm bg-gray-200 text-gray-800 rounded-md hover:bg-gray-300 transition disabled:opacity-50 disabled:cursor-not-allowed"
                  >
                    {{ isUploadingAvatar ? "Đang tải..." : "Thay đổi ảnh" }}
                  </button>
                  <!-- Hidden File Input -->
                  <input
                    type="file"
                    ref="avatarInput"
                    @change="handleAvatarSelected"
                    accept="image/png, image/jpeg, image/gif, image/webp"
                    class="hidden"
                  />
                  <!-- Upload Error Message -->
                  <p
                    v-if="avatarUploadError"
                    class="text-red-600 text-xs mt-2 text-center"
                  >
                    {{ avatarUploadError }}
                  </p>
                </div>
                <!-- === End Avatar Upload Section === -->
                <form @submit.prevent="saveChanges" class="space-y-4">
                  <!-- Form fields (Alias, Username, Email, Phone, Address, Gender) -->
                  <div>
                    <label class="block font-medium mb-1 text-sm"
                      >Họ và tên</label
                    ><input
                      type="text"
                      v-model="editableProfileData.alias"
                      class="input"
                      required
                    />
                  </div>
                  <div>
                    <label class="block font-medium mb-1 text-sm"
                      >Tên người dùng</label
                    ><input
                      type="text"
                      v-model="editableProfileData.username"
                      class="input"
                      disabled
                      required
                    />
                  </div>
                  <div>
                    <label class="block font-medium mb-1 text-sm">Email</label
                    ><input
                      type="email"
                      v-model="editableProfileData.email"
                      disabled
                      class="input bg-gray-100 cursor-not-allowed"
                    />
                  </div>
                  <div>
                    <label class="block font-medium mb-1 text-sm"
                      >Số điện thoại</label
                    ><input
                      type="tel"
                      placeholder="Nhập số điện thoại"
                      v-model="editableProfileData.phone"
                      class="input"
                    />
                  </div>
                  <div>
                    <label class="block font-medium mb-1 text-sm">Địa chỉ</label
                    ><input
                      type="text"
                      placeholder="Ví dụ: Hà Nội, Việt Nam"
                      v-model="editableProfileData.address"
                      class="input"
                    />
                  </div>
                  <div>
                    <label>Giới tính</label>
                    <div class="flex items-center space-x-6">
                      <label
                        ><input
                          type="radio"
                          value="MALE"
                          v-model="editableProfileData.gender"
                        /><span>Nam</span></label
                      >
                      <!-- Adjust value if API expects different enum -->
                      <label
                        ><input
                          type="radio"
                          value="FEMALE"
                          v-model="editableProfileData.gender"
                        /><span>Nữ</span></label
                      >
                      <label
                        ><input
                          type="radio"
                          value="UNIDENTIFIED"
                          v-model="editableProfileData.gender"
                        /><span>Không xác định</span></label
                      >
                    </div>
                  </div>
                  <!-- Action buttons -->
                  <div class="flex justify-end mt-6 space-x-3 pt-4 border-t">
                    <button
                      type="button"
                      @click="showEditModal = false"
                      class="px-4 py-2 bg-gray-200 rounded-md hover:bg-gray-300 text-gray-800 font-medium transition"
                    >
                      Hủy
                    </button>
                    <button
                      type="submit"
                      class="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 font-medium transition"
                    >
                      Lưu thay đổi
                    </button>
                  </div>
                </form>
              </div>
            </div>

            <!-- Info/Settings Tabs and Content -->
            <div class="content-area mt-6">
              <!-- Added mt-6 -->
              <div class="animate-fade-in">
                <!-- Tabs Container -->
                <div class="relative mb-6">
                  <div
                    class="flex w-full border border-gray-200 rounded-xl overflow-hidden relative bg-gray-50"
                  >
                    <button
                      @click="tab = 'info'"
                      :class="[
                        'flex-1 text-center py-3 text-sm font-semibold z-10 transition-colors duration-300',
                        tab === 'info'
                          ? 'text-blue-600'
                          : 'text-gray-600 hover:text-gray-900',
                      ]"
                    >
                      Thông tin cá nhân
                    </button>
                    <button
                      @click="tab = 'settings'"
                      :class="[
                        'flex-1 text-center py-3 text-sm font-semibold z-10 transition-colors duration-300',
                        tab === 'settings'
                          ? 'text-blue-600'
                          : 'text-gray-600 hover:text-gray-900',
                      ]"
                    >
                      Cài đặt tài khoản
                    </button>
                    <div
                      class="absolute bottom-0 h-1 bg-blue-600 transition-all duration-300 ease-in-out"
                      :style="{
                        width: '50%',
                        left: tab === 'info' ? '0%' : '50%',
                      }"
                    ></div>
                  </div>
                </div>

                <!-- Tab Content (Info) -->
                <div v-show="tab === 'info'" class="animate-fade-in-delay">
                  <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                    <!-- Personal Info -->
                    <div class="bg-white p-6 rounded-xl border border-gray-200">
                      <h3
                        class="font-semibold text-lg md:text-xl text-gray-800 mb-6 flex items-center gap-2"
                      >
                        <i class="fas fa-user text-blue-600"></i> Thông tin cá
                        nhân
                      </h3>
                      <div class="space-y-4 text-gray-700 text-sm md:text-base">
                        <!-- Fields: Email, Phone, Address, Join Date, Gender -->
                        <div class="flex items-start gap-3">
                          <i
                            class="fas fa-envelope text-blue-500 w-5 mt-1 text-center"
                          ></i>
                          <div>
                            <p
                              class="text-xs font-semibold text-gray-500 uppercase tracking-wider"
                            >
                              Email
                            </p>
                            <p>{{ displayProfile.email }}</p>
                          </div>
                        </div>
                        <div class="flex items-start gap-3">
                          <i
                            class="fas fa-phone text-blue-500 w-5 mt-1 text-center"
                          ></i>
                          <div>
                            <p
                              class="text-xs font-semibold text-gray-500 uppercase tracking-wider"
                            >
                              Số điện thoại
                            </p>
                            <p>
                              {{
                                displayProfile.phone
                                  ? displayProfile.phone
                                  : "Chưa cung cấp"
                              }}
                            </p>
                          </div>
                        </div>
                        <div class="flex items-start gap-3">
                          <i
                            class="fas fa-map-marker-alt text-blue-500 w-5 mt-1 text-center"
                          ></i>
                          <div>
                            <p
                              class="text-xs font-semibold text-gray-500 uppercase tracking-wider"
                            >
                              Địa chỉ
                            </p>
                            <p>
                              {{
                                displayProfile.address
                                  ? displayProfile.address
                                  : "Chưa cung cấp"
                              }}
                            </p>
                          </div>
                        </div>
                        <div class="flex items-start gap-3">
                          <i
                            class="fas fa-calendar-alt text-blue-500 w-5 mt-1 text-center"
                          ></i>
                          <div>
                            <p
                              class="text-xs font-semibold text-gray-500 uppercase tracking-wider"
                            >
                              Ngày tham gia
                            </p>
                            <p>{{ formatedDate(displayProfile.created) }}</p>
                          </div>
                        </div>
                        <div class="flex items-start gap-3">
                          <i
                            class="fa-solid fa-venus-mars text-blue-500 w-5 mt-1 text-center"
                          ></i>
                          <div>
                            <p
                              class="text-xs font-semibold text-gray-500 uppercase tracking-wider"
                            >
                              Giới tính
                            </p>
                            <p>{{ displayGender }}</p>
                          </div>
                        </div>
                      </div>
                      <!-- Roles -->
                      <div
                        v-if="roles && roles.length > 0"
                        class="mt-6 pt-4 border-t border-gray-200"
                      >
                        <p
                          class="font-semibold text-gray-600 mb-3 flex items-center gap-2"
                        >
                          <i class="fas fa-tags text-blue-500"></i>Vai trò:
                        </p>
                        <div class="flex flex-wrap gap-2">
                          <span
                            v-for="role in roles"
                            :key="role.roleId"
                            :class="[
                              'px-3 py-1 rounded-full text-xs font-medium flex items-center gap-1',
                              getRoleColor(role.roleName),
                            ]"
                            ><i :class="getRoleIcon(role.roleName)"></i>
                            {{ role.roleName }}</span
                          >
                        </div>
                      </div>
                    </div>
                    <!-- Reading Stats -->
                    <div class="bg-white p-6 rounded-xl border border-gray-200">
                      <h3
                        class="font-semibold text-lg md:text-xl text-gray-800 mb-6 flex items-center gap-2"
                      >
                        <i class="fa-solid fa-chart-line text-blue-600"></i>
                        Thống kê đọc truyện
                      </h3>
                      <div class="grid grid-cols-2 gap-4 text-center">
                        <!-- Stats: Đã đọc, Đang đọc, Yêu thích, Thời gian đọc -->
                        <div
                          class="bg-blue-50 p-4 rounded-xl border border-blue-100"
                        >
                          <i
                            class="fa-solid fa-book text-blue-500 text-2xl mb-2"
                          ></i>
                          <p class="text-xl font-bold text-blue-800">127</p>
                          <p class="text-xs text-gray-600 mt-1 uppercase">
                            Đã đọc
                          </p>
                        </div>
                        <div
                          class="bg-green-50 p-4 rounded-xl border border-green-100"
                        >
                          <i
                            class="fa-solid fa-book-open text-green-500 text-2xl mb-2"
                          ></i>
                          <p class="text-xl font-bold text-green-800">3</p>
                          <p class="text-xs text-gray-600 mt-1 uppercase">
                            Đang đọc
                          </p>
                        </div>
                        <div
                          class="bg-red-50 p-4 rounded-xl border border-red-100"
                        >
                          <i
                            class="fa-solid fa-heart text-red-500 text-2xl mb-2"
                          ></i>
                          <p class="text-xl font-bold text-red-800">45</p>
                          <p class="text-xs text-gray-600 mt-1 uppercase">
                            Yêu thích
                          </p>
                        </div>
                        <div
                          class="bg-purple-50 p-4 rounded-xl border border-purple-100"
                        >
                          <i
                            class="fa-solid fa-clock text-purple-500 text-2xl mb-2"
                          ></i>
                          <p class="text-xl font-bold text-purple-800">320h</p>
                          <p class="text-xs text-gray-600 mt-1 uppercase">
                            Thời gian đọc
                          </p>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- Tab Content (Settings) -->
                <div v-show="tab === 'settings'" class="animate-fade-in-delay">
                  <div
                    class="p-6 bg-white rounded-xl border border-gray-200 text-gray-700 space-y-8"
                  >
                    <!-- Settings sections: Change Password, Notifications, Display & Security -->
                    <!-- Change Password -->
                    <div>
                      <h2
                        class="text-lg font-semibold mb-4 flex items-center gap-2 text-gray-800"
                      >
                        <i
                          class="fas fa-lock text-blue-500 w-5 text-center"
                        ></i>
                        Thay đổi mật khẩu
                      </h2>
                      <div class="space-y-4 max-w-md">
                        <input
                          type="password"
                          placeholder="Mật khẩu hiện tại"
                          class="input"
                        /><input
                          type="password"
                          placeholder="Mật khẩu mới (ít nhất 8 ký tự)"
                          class="input"
                        /><input
                          type="password"
                          placeholder="Xác nhận mật khẩu mới"
                          class="input"
                        /><button
                          class="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 transition text-sm font-medium"
                        >
                          Cập nhật mật khẩu
                        </button>
                      </div>
                    </div>
                    <!-- Notification Settings -->
                    <div>
                      <h2
                        class="text-lg font-semibold mb-4 flex items-center gap-2 text-gray-800"
                      >
                        <i
                          class="fas fa-bell text-blue-500 w-5 text-center"
                        ></i>
                        Cài đặt thông báo
                      </h2>
                      <div class="space-y-4">
                        <div
                          class="flex justify-between items-center p-3 bg-gray-50 rounded-lg border"
                        >
                          <div>
                            <p class="font-medium text-sm">
                              Thông báo qua email
                            </p>
                            <p class="text-xs text-gray-500">
                              Cập nhật truyện mới, tin tức quan trọng.
                            </p>
                          </div>
                          <Switch v-model="settings.email" />
                        </div>
                        <div
                          class="flex justify-between items-center p-3 bg-gray-50 rounded-lg border"
                        >
                          <div>
                            <p class="font-medium text-sm">
                              Thông báo bình luận
                            </p>
                            <p class="text-xs text-gray-500">
                              Khi có trả lời bình luận của bạn.
                            </p>
                          </div>
                          <Switch v-model="settings.comment" />
                        </div>
                        <div
                          class="flex justify-between items-center p-3 bg-gray-50 rounded-lg border"
                        >
                          <div>
                            <p class="font-medium text-sm">Cập nhật hệ thống</p>
                            <p class="text-xs text-gray-500">
                              Thông báo bảo trì, tính năng mới.
                            </p>
                          </div>
                          <Switch v-model="settings.system" />
                        </div>
                      </div>
                    </div>
                    <!-- Display & Security -->
                    <div>
                      <h2
                        class="text-lg font-semibold mb-4 flex items-center gap-2 text-gray-800"
                      >
                        <i
                          class="fas fa-palette text-blue-500 w-5 text-center"
                        ></i>
                        Giao diện & Bảo mật
                      </h2>
                      <div class="space-y-4">
                        <div
                          class="flex justify-between items-center p-3 bg-gray-50 rounded-lg border"
                        >
                          <p class="font-medium text-sm">Chế độ tối</p>
                          <Switch v-model="settings.darkMode" />
                        </div>
                        <div
                          class="flex justify-between items-center p-3 bg-gray-50 rounded-lg border"
                        >
                          <div>
                            <p class="font-medium text-sm">
                              Xác thực hai yếu tố (2FA)
                            </p>
                            <p class="text-xs text-gray-500">
                              Tăng cường bảo mật tài khoản.
                            </p>
                          </div>
                          <Switch v-model="settings.twoFactor" />
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <!-- === End 'Hồ sơ' specific content === -->

        <!-- Section: Lịch sử giao dịch (UPDATED with Mixin State) -->
        <div v-if="activeTab === 'Lịch sử giao dịch'">
          <div
            class="bg-white rounded-xl shadow-md border border-gray-200 animate-fade-in"
          >
            <!-- Header (No Changes) -->
            <h3
              class="font-semibold text-lg md:text-xl text-gray-800 my-4 flex items-center justify-center gap-2"
            >
              <i class="fa-solid fa-receipt text-blue-600 w-5 text-center"></i>
              Lịch sử giao dịch
            </h3>

            <!-- Loading State (Use Mixin State) -->
            <div
              v-if="pagination.userTransactions.isLoading"
              class="text-center p-10"
            >
              <i class="fas fa-spinner fa-spin text-blue-500 text-3xl"></i>
              <p class="mt-2 text-gray-500">Đang tải giao dịch...</p>
            </div>

            <!-- Error State (Use Mixin State) -->
            <div
              v-else-if="pagination.userTransactions.error"
              class="text-center p-10 bg-red-50 rounded-b-xl"
            >
              <i
                class="fas fa-exclamation-triangle text-red-500 text-3xl mb-3"
              ></i>
              <p class="text-red-700 font-medium">Lỗi tải dữ liệu</p>
              <!-- Display the error message from the mixin -->
              <p class="text-red-600 text-sm mt-1">
                {{ pagination.userTransactions.error }}
              </p>
              <!-- Retry button calls the mixin's fetch dispatcher -->
              <button
                @click="this.fetchUserTransactionData()"
                class="mt-4 px-4 py-1.5 bg-blue-600 text-white text-sm rounded hover:bg-blue-700"
              >
                Thử lại
              </button>
            </div>

            <!-- Content Area (No Error, Not Loading) -->
            <div v-else class="p-0 md:p-0">
              <!-- No Data State (Use Mixin State) -->
              <div
                v-if="!pagination.userTransactions.items.length"
                class="text-center py-10 px-4 bg-gray-50 rounded-b-xl"
              >
                <i
                  class="fa-solid fa-cash-register text-4xl text-gray-400 mb-4"
                ></i>
                <p class="text-gray-500">Chưa có lịch sử giao dịch nào.</p>
              </div>

              <!-- Transaction Table (Use Mixin State) -->
              <div v-else class="overflow-x-auto">
                <table class="w-full min-w-[700px] text-left text-sm">
                  <thead class="bg-gray-100 text-gray-600 uppercase text-xs">
                    <tr>
                      <!-- Table Headers -->
                      <th class="p-3 font-semibold">Mã GD</th>
                      <th class="p-3 font-semibold">Ngày tạo</th>
                      <th class="p-3 font-semibold">Loại</th>
                      <th class="p-3 font-semibold">Phương thức</th>
                      <th class="p-3 font-semibold text-right">Số tiền</th>
                      <th class="p-3 font-semibold text-center">Trạng thái</th>
                      <th class="p-3 font-semibold">Mô tả</th>
                      <th class="p-3 font-semibold">Đã xác thực</th>
                    </tr>
                  </thead>
                  <tbody class="divide-y divide-gray-200">
                    <!-- Iterate over mixin's items -->
                    <tr
                      v-for="tx in pagination.userTransactions.items"
                      :key="tx.id"
                      class="hover:bg-gray-50"
                    >
                      <!-- Table Data Cells (use helper methods) -->
                      <td class="p-3 ...">{{ tx.transactionId }}</td>
                      <td class="p-3 ...">
                        {{ formatedDate(tx.createAt, true) }}
                      </td>
                      <td class="p-3 ...">
                        {{ getTransactionTypeLabel(tx.transactionType) }}
                      </td>
                      <td class="p-3 ...">{{ tx.paymentMethod || "N/A" }}</td>
                      <td
                        class="p-3 text-right ..."
                        :class="
                          tx.transactionType === 'DEPOSIT'
                            ? 'text-green-600'
                            : 'text-red-600'
                        "
                      >
                        {{ formatCurrency(tx.amount) }}
                      </td>
                      <td class="p-3 text-center">
                        <span
                          :class="[
                            'px-2.5 py-0.5 rounded-full text-xs font-medium',
                            getStatusClass(tx.status),
                          ]"
                        >
                          {{ getStatusLabel(tx.status) }}
                        </span>
                      </td>
                      <td
                        class="p-3 ... truncate"
                        :title="tx.description || ''"
                      >
                        {{ tx.description || "-" }}
                      </td>
                      <td class="p-3">
                        <span
                          :class="[
                            'px-2.5 py-0.5 rounded-full text-xs font-medium',
                            tx.legitimate
                              ? 'bg-green-100 text-green-600'
                              : 'bg-red-100 text-red-600',
                          ]"
                        >
                          {{ tx.legitimate ? "Đã xác thực" : "Chưa xác thực" }}
                        </span>
                      </td>
                    </tr>
                  </tbody>
                </table>

                <!-- Pagination Component (Use Mixin State & Methods) -->
                <div
                  v-if="pagination.userTransactions.totalPages > 1"
                  class="p-4 border-t border-gray-200"
                >
                  <PagePagination
                    :currentPage="pagination.userTransactions.currentPage"
                    :totalPages="pagination.userTransactions.totalPages"
                    @previousPage="previousPage('userTransactions')"
                    @nextPage="nextPage('userTransactions')"
                    @goToPage="goToPage('userTransactions', $event)"
                  />
                </div>
              </div>
                <!-- === End 'Hồ sơ' specific content === -->


                <!-- Section: Lịch sử giao dịch (UPDATED with Mixin State) -->
                <div v-if="activeTab === 'Lịch sử giao dịch'">
                    <div class="bg-white rounded-xl shadow-md border border-gray-200 animate-fade-in">
                        <!-- Header (No Changes) -->
                        <h3
                            class="font-semibold text-lg md:text-xl text-gray-800 my-4 flex items-center justify-center gap-2">
                            <i class="fa-solid fa-receipt text-blue-600 w-5 text-center"></i> Lịch sử giao dịch
                        </h3>

                        <!-- Loading State (Use Mixin State) -->
                        <div v-if="pagination.userTransactions.isLoading" class="text-center p-10">
                            <i class="fas fa-spinner fa-spin text-blue-500 text-3xl"></i>
                            <p class="mt-2 text-gray-500">Đang tải giao dịch...</p>
                        </div>

                        <!-- Error State (Use Mixin State) -->
                        <div v-else-if="pagination.userTransactions.error"
                            class="text-center p-10 bg-red-50 rounded-b-xl">
                            <i class="fas fa-exclamation-triangle text-red-500 text-3xl mb-3"></i>
                            <p class="text-red-700 font-medium">Lỗi tải dữ liệu</p>
                            <!-- Display the error message from the mixin -->
                            <p class="text-red-600 text-sm mt-1">{{ pagination.userTransactions.error }}</p>
                            <!-- Retry button calls the mixin's fetch dispatcher -->
                            <button @click="this.fetchUserTransactionData()"
                                class="mt-4 px-4 py-1.5 bg-blue-600 text-white text-sm rounded hover:bg-blue-700">
                                Thử lại
                            </button>
                        </div>

                        <!-- Content Area (No Error, Not Loading) -->
                        <div v-else class="p-0 md:p-0">
                            <!-- No Data State (Use Mixin State) -->
                            <div v-if="!pagination.userTransactions.items.length"
                                class="text-center py-10 px-4 bg-gray-50 rounded-b-xl">
                                <i class="fa-solid fa-cash-register text-4xl text-gray-400 mb-4"></i>
                                <p class="text-gray-500">Chưa có lịch sử giao dịch nào.</p>
                            </div>

                            <!-- Transaction Table (Use Mixin State) -->
                            <div v-else class="overflow-x-auto">
                                <table class="w-full min-w-[700px] text-left text-sm">
                                    <thead class="bg-gray-100 text-gray-600 uppercase text-xs">
                                        <tr>
                                            <!-- Table Headers -->
                                            <th class="p-3 font-semibold">Mã GD</th>
                                            <th class="p-3 font-semibold">Ngày tạo</th>
                                            <th class="p-3 font-semibold">Loại</th>
                                            <th class="p-3 font-semibold">Phương thức</th>
                                            <th class="p-3 font-semibold text-right">Số tiền</th>
                                            <th class="p-3 font-semibold text-center">Trạng thái</th>
                                            <!-- <th class="p-3 font-semibold">Mô tả</th> -->
                                            <th class="p-3 font-semibold">Đã xác thực</th>
                                        </tr>
                                    </thead>
                                    <tbody class="divide-y divide-gray-200">
                                        <!-- Iterate over mixin's items -->
                                        <tr v-for="tx in pagination.userTransactions.items" :key="tx.id"
                                            class="hover:bg-gray-50">
                                            <!-- Table Data Cells (use helper methods) -->
                                            <td class="p-3 ...">{{ tx.transactionId }}</td>
                                            <td class="p-3 ...">{{ formatedDate(tx.createAt, true) }}</td>
                                            <td class="p-3 ...">{{ getTransactionTypeLabel(tx.transactionType) }}</td>
                                            <td class="p-3 ...">{{ tx.paymentMethod || 'N/A' }}</td>
                                            <td class="p-3 text-right ..."
                                                :class="tx.transactionType === 'DEPOSIT' ? 'text-green-600' : 'text-red-600'">
                                                {{ tx.transactionType === 'DEPOSIT' ? formatCurrency(tx.amount) : formatCurrencyStar(tx.amount) }}
                                            </td>
                                            <td class="p-3 text-center">
                                                <span
                                                    :class="['px-2.5 py-0.5 rounded-full text-xs font-medium', getStatusClass(tx.status)]">
                                                    {{ getStatusLabel(tx.status) }}
                                                </span>
                                            </td>
                                            <!-- <td class="p-3 ... truncate" :title="tx.description || ''">{{ tx.description
                                                || '-' }}</td> -->
                                            <td class="p-3 ">
                                                <span
                                                    :class="['px-2.5 py-0.5 rounded-full text-xs font-medium', tx.legitimate ? 'bg-green-100 text-green-600' : 'bg-red-100 text-red-600']">
                                                    {{ tx.legitimate ? 'Đã xác thực' : 'Chưa xác thực' }}
                                                </span>
                                            </td>
                                        </tr>
                                    </tbody>
                                </table>

                                <!-- Pagination Component (Use Mixin State & Methods) -->
                                <div v-if="pagination.userTransactions.totalPages > 1"
                                    class="p-4 border-t border-gray-200">
                                    <PagePagination :currentPage="pagination.userTransactions.currentPage"
                                        :totalPages="pagination.userTransactions.totalPages"
                                        @previousPage="previousPage('userTransactions')"
                                        @nextPage="nextPage('userTransactions')"
                                        @goToPage="goToPage('userTransactions', $event)" />
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

            </div>
          </div>
        </div>
      </div>
      <!-- Fallback if user exists but profile couldn't load -->
      <div
        v-else-if="user && !isLoadingProfile && !profileError"
        class="text-center p-10"
      >
        <p class="text-gray-500">Không thể hiển thị thông tin hồ sơ.</p>
      </div>
      <!-- Message when logged out / no user -->
      <div v-else-if="!user && !isLoadingProfile" class="text-center p-10">
        <p class="text-gray-500">Vui lòng đăng nhập để xem hồ sơ.</p>
      </div>
    </main>
  </div>
</template>
<style scoped>
.input {
  @apply w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:outline-none text-sm transition duration-150 ease-in-out;
}

/* Simple fade-in animation */
@keyframes fadeIn {
  from {
    opacity: 0;
  }

  to {
    opacity: 1;
  }
}

.animate-fade-in {
  animation: fadeIn 0.5s ease-out forwards;
}

/* Delayed fade-in for tab content */
@keyframes fadeInDelay {
  0% {
    opacity: 0;
    transform: translateY(10px);
  }

  50% {
    opacity: 0;
    transform: translateY(10px);
  }

  /* Delay phase */
  100% {
    opacity: 1;
    transform: translateY(0);
  }
}

.animate-fade-in-delay {
  animation: fadeInDelay 0.6s ease-out forwards;
  /* Slightly longer duration including delay */
}
</style>
