
import { format } from 'date-fns';
export default {
  data() {
    return {
    };
  },
  methods: {
      formatedDate(date) {
          if (!date) return "Not found date";

          const dateF = new Date(date);
          if (isNaN(dateF.getTime())) return "Date is not valid";

          return format(dateF, 'dd-MM-yyyy HH:mm');
      },
  },
};
