<template>
  <section class="bg-white shadow rounded p-4">
    <div class="grid grid-cols-2 gap-4 text-sm">
      <div>
        <p class="text-gray-600">Nama Properti</p>
        <p class="font-medium">{{ property.propertyName }}</p>
      </div>
      <div>
        <p class="text-gray-600">ID Properti</p>
        <p class="font-medium">{{ property.propertyID }}</p>
      </div>

      <div>
        <p class="text-gray-600">Deskripsi</p>
        <p>{{ property.description }}</p>
      </div>

      <div>
        <p class="text-gray-600">Pendapatan</p>
        <p>Rp {{ formatNumber(property.income) }}</p>
      </div>

      <div>
        <p class="text-gray-600">Tipe</p>
        <p>{{ typeLabel(property.type) }}</p>
      </div>

      <div>
        <p class="text-gray-600">Provinsi</p>
        <p>{{ provinceLabel(property.province) }}</p>
      </div>

      <div class="col-span-2">
        <p class="text-gray-600">Alamat</p>
        <p>{{ property.address }}</p>
      </div>

      <div>
        <p class="text-gray-600">Total Kamar</p>
        <p>{{ property.totalRoom }}</p>
      </div>

      <div>
        <p class="text-gray-600">Nama Pemilik</p>
        <p>{{ property.ownerName }}</p>
      </div>

      <div>
        <p class="text-gray-600">ID Pemilik</p>
        <p class="font-mono break-all">{{ property.ownerID }}</p>
      </div>

      <div>
        <p class="text-gray-600">Dibuat</p>
        <p>{{ formatDate(property.createdAt) }}</p>
      </div>

      <div>
        <p class="text-gray-600">Terakhir Diubah</p>
        <p>{{ formatDate(property.updatedAt) }}</p>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import type { Property } from '@/interfaces/property.interface'

defineProps<{
  property: Property
}>()

function formatDate(d: string | null) {
  if (!d) return '-'
  const dt = new Date(d)
  return dt.toLocaleString()
}

function formatNumber(n: number | string) {
  if (n == null) return '0'
  return Intl.NumberFormat('id-ID').format(Number(n))
}

function typeLabel(t: number) {
  switch (t) {
    case 1: return 'Hotel'
    case 2: return 'Apartment'
    case 3: return 'Villa'
    default: return String(t)
  }
}

function provinceLabel(p: number) {
  return String(p)
}
</script>