<template>
  <view class="nav-bar" :style="{ backgroundColor: bgColor }">
    <view class="nav-bar__left" @click="handleBack">
      <uni-icons v-if="showBack" type="back" size="24" color="#333"></uni-icons>
      <view v-else class="nav-bar__left-content">
        <slot name="left"></slot>
      </view>
    </view>
    <view class="nav-bar__title">{{ title }}</view>
    <view class="nav-bar__right">
      <slot name="right"></slot>
    </view>
  </view>
</template>

<script setup>

const props = defineProps({
  title: {
    type: String,
    default: ''
  },
  showBack: {
    type: Boolean,
    default: true
  },
  bgColor: {
    type: String,
    default: '#fff'
  }
});

const emit = defineEmits(['back']);

const handleBack = () => {
  emit('back');
  uni.navigateBack();
};
</script>

<style lang="scss" scoped>
.nav-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 44px;
  padding: 0 16px;
  position: relative;
  z-index: 999;
  
  &__left {
    width: 44px;
    height: 44px;
    display: flex;
    align-items: center;
    justify-content: flex-start;
    
    &-content {
      width: 100%;
    }
  }
  
  &__title {
    flex: 1;
    text-align: center;
    font-size: 16px;
    font-weight: 600;
    color: #333;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  
  &__right {
    width: 44px;
    height: 44px;
    display: flex;
    align-items: center;
    justify-content: flex-end;
  }
}
</style>