import React from 'react';
import { StyleSheet, Text, View } from 'react-native';

interface ReviewDto {
  score: number;
  comment: string;
  authorId: string;
  userReviewedId: string;
  authorUsername: string;
  date: string;
}

interface ReviewListProps {
  reviews: ReviewDto[];
  email?: string;
}

export default function ReviewList({ reviews, email }: ReviewListProps) {
  const isEmpty = reviews.length === 0;
 

  return (
    <View style={styles.reviewSection}>
      <Text style={styles.title}>Recensioni Ricevute</Text>

      {isEmpty ? (
        <Text style={styles.emptyMessage}>
          Nessuna recensione disponibile.
        </Text>
      ) : (
        reviews.map((review, index) => (
          <View key={index} style={styles.reviewBlock}>
            <Text style={styles.reviewTitle}>#{index + 1}</Text>
            <Text style={styles.reviewStars}>
              {'★'.repeat(review.score)}{'☆'.repeat(5 - review.score)}
            </Text>
            <Text style={styles.reviewField}>“{review.comment}”</Text>
            <Text style={styles.reviewMeta}>Autore: {review.authorUsername}</Text>
            <Text style={styles.reviewMeta}>
              Data: {new Date(review.date).toLocaleDateString('it-IT')}
            </Text>
            
            {index < reviews.length - 1 && <View style={styles.reviewDivider} />}
          </View>
        ))
      )}
    </View>
  );
}

const styles = StyleSheet.create({
  reviewSection: {
    backgroundColor: '#ffffff',
    borderRadius: 12,
    padding: 20,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
    marginBottom: 20,
  },
  title: {
    fontSize: 22,
    fontWeight: 'bold',
    color: '#007aff',
    marginBottom: 16,
  },
  emptyMessage: {
    fontSize: 16,
    color: '#888',
    fontStyle: 'italic',
    textAlign: 'center',
    marginTop: 10,
  },
  reviewBlock: {
    backgroundColor: '#eef5ff',
    borderRadius: 12,
    padding: 16,
    marginBottom: 16,
  },
  reviewTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#005bb5',
    marginBottom: 10,
  },
  reviewStars: {
    fontSize: 18,
    color: '#f1c40f',
    marginBottom: 6,
  },
  reviewField: {
    fontSize: 15,
    marginBottom: 6,
    color: '#333',
    fontStyle: 'italic',
  },
  reviewMeta: {
    fontSize: 14,
    color: '#666',
  },
  reviewDivider: {
    height: 1,
    backgroundColor: '#ddd',
    marginTop: 16,
  },
});