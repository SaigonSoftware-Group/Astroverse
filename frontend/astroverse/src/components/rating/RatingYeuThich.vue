<template>
    <div>
        <div v-for="(book, index) in books" :key="book.id">
            <RatingCard :book="book" :rank="index + 1" />
        </div>
    </div>
</template>

<script>
import RatingCard from '../storycard/RatingCard.vue';

export default {
    components: { RatingCard },
    data() {
        return {
        };
    },

    props: {
        books: {
            type: Array,
            required: true,
        },
    },
};
</script>
