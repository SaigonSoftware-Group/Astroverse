import { getRoleById } from "../../services/accountService";

export default {
    data() {
        return {
            roles: [],
        };
    },

    methods: {
        async fetchRoleListById(roleIds) {
            try {
                if (!roleIds) {
                    console.log("No role found");
                }

                console.log("Role IDs:", roleIds);

                const promises = roleIds.map((id) => getRoleById(id));
                const responses = await Promise.all(promises);
                this.roles = responses.map((response) => response.payload);

                console.log("Roles:", this.roles);

            } catch (error) {
                console.error("Get RoleList failed:", error);
            }
        },
    },
};
