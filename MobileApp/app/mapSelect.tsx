// app/map/select.tsx
import MapScreen from '@/components/MapViewScreen';
import { useLocalSearchParams, useRouter } from 'expo-router';
import React from 'react';

export default function MapSelectScreen() {
  const router = useRouter();
  const {
    latitude = '0',
    longitude = '0',
    address = '',
   token = '0',           // ← recupero token
   ISOstart = new Date().toISOString(), // ← recupero startTime ISO
   detailsParam = '',     // ← recupero dettagli
   vehicleType = '',
  } = useLocalSearchParams<{
    latitude?: string;
    longitude?: string;
    address?: string;
   token?: string;
   ISOstart?: string;
  detailsParam?: string;
  vehicleType?:string,
  }>();

  return (
    <MapScreen
      initialMode="select"
      initLat={parseFloat(latitude)}
      initLng={parseFloat(longitude)}
      initAddress={address}
      onConfirm={(lat: number, lng: number, addr: string) => {
        // rimonta Parking senza smontarlo e passa i nuovi param
        router.replace({
          pathname: '/Parking',
          params: {
            latitude: lat.toString(),
            longitude: lng.toString(),
            address: addr,
           token: token,                 
           ISOstart: ISOstart,           
           detailsParam: detailsParam,   
           vehicleType: vehicleType,
          },
        });
      }}
      onCancel={() => {
        // semplicemente chiudi il modal
        router.back();
      }}
    />
  );
}
