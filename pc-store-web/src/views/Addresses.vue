<script setup lang="ts">
import { ref, onMounted } from 'vue'
import type { Address } from '../types'
import { getAddresses, addAddress, updateAddress, deleteAddress } from '../api/address'
import { ElMessage, ElMessageBox } from 'element-plus'

const addresses = ref<Address[]>([])
const showDialog = ref(false)
const editingId = ref<number | null>(null)
const form = ref({
  name: '', phone: '', province: '', city: '', district: '', street: '', detailAddress: '', isDefault: false
})

onMounted(loadAddresses)

async function loadAddresses() {
  const res = await getAddresses()
  addresses.value = res.data
}

function openAdd() {
  editingId.value = null
  form.value = { name: '', phone: '', province: '', city: '', district: '', street: '', detailAddress: '', isDefault: false }
  showDialog.value = true
}

function openEdit(addr: Address) {
  editingId.value = addr.id
  form.value = { ...addr }
  showDialog.value = true
}

async function handleSubmit() {
  if (!form.value.name || !form.value.phone || !form.value.province || !form.value.city || !form.value.district || !form.value.detailAddress) {
    ElMessage.warning('Please fill in required fields')
    return
  }
  if (editingId.value) {
    await updateAddress(editingId.value, form.value as any)
    ElMessage.success('Address updated')
  } else {
    await addAddress(form.value as any)
    ElMessage.success('Address added')
  }
  showDialog.value = false
  await loadAddresses()
}

async function handleDelete(id: number) {
  await ElMessageBox.confirm('Delete this address?', 'Confirm')
  await deleteAddress(id)
  ElMessage.success('Address deleted')
  await loadAddresses()
}
</script>

<template>
  <div>
    <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:20px">
      <h2>My Addresses</h2>
      <el-button type="primary" @click="openAdd">Add Address</el-button>
    </div>

    <el-empty v-if="addresses.length === 0" description="No addresses" />

    <el-card v-for="addr in addresses" :key="addr.id" style="margin-bottom: 12px">
      <div style="display:flex;justify-content:space-between;align-items:flex-start">
        <div>
          <p><strong>{{ addr.name }}</strong> {{ addr.phone }}
            <el-tag v-if="addr.isDefault" size="small" type="success" style="margin-left:8px">Default</el-tag>
          </p>
          <p style="color:#909399;margin-top:4px">{{ addr.province }} {{ addr.city }} {{ addr.district }} {{ addr.street }} {{ addr.detailAddress }}</p>
        </div>
        <div>
          <el-button text type="primary" @click="openEdit(addr)">Edit</el-button>
          <el-button text type="danger" @click="handleDelete(addr.id)">Delete</el-button>
        </div>
      </div>
    </el-card>

    <el-dialog v-model="showDialog" :title="editingId ? 'Edit Address' : 'Add Address'" width="500px">
      <el-form label-width="120px">
        <el-form-item label="Name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="Phone"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="Province"><el-input v-model="form.province" /></el-form-item>
        <el-form-item label="City"><el-input v-model="form.city" /></el-form-item>
        <el-form-item label="District"><el-input v-model="form.district" /></el-form-item>
        <el-form-item label="Street"><el-input v-model="form.street" /></el-form-item>
        <el-form-item label="Detail Address"><el-input v-model="form.detailAddress" type="textarea" /></el-form-item>
        <el-form-item label="Default"><el-switch v-model="form.isDefault" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">Cancel</el-button>
        <el-button type="primary" @click="handleSubmit">Save</el-button>
      </template>
    </el-dialog>
  </div>
</template>
