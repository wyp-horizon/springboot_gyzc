<template>
  <div class="demand">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>捐赠需求管理</span>
          <el-button type="primary" @click="handleAdd">发布需求</el-button>
        </div>
      </template>
      <el-table :data="tableData" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="需求标题" min-width="200" />
        <el-table-column prop="area" label="地区" width="150" />
        <el-table-column prop="category" label="物品分类" width="120">
          <template #default="{ row }">
            {{ getCategoryLabel(row.category) }}
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="需求数量" width="100" />
        <el-table-column prop="received" label="已收到" width="100" />
        <el-table-column prop="priority" label="优先级" width="100">
          <template #default="{ row }">
            <el-tag :type="row.priority === '紧急' ? 'danger' : 'primary'">{{ row.priority }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'info'">{{ row.status === 'active' ? '进行中' : '已完成' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="180" />
        <el-table-column label="操作" width="350" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" link @click="handleComplete(row)" v-if="row.status === 'active'">完成</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        style="margin-top: 20px; justify-content: flex-end"
        @current-change="loadData"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="需求标题">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="地区">
          <el-cascader
            v-model="areaArray"
            :options="areaOptions"
            :props="areaProps"
            clearable
            placeholder="请选择地区"
            style="width: 100%"
            @change="handleAreaChange"
          />
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="form.address" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="物品分类">
          <el-select v-model="form.category" style="width: 100%">
            <el-option label="衣物" value="clothes" />
            <el-option label="书籍" value="books" />
            <el-option label="文具" value="stationery" />
            <el-option label="生活用品" value="daily" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="需求数量">
          <el-input-number v-model="form.totalQuantity" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="已收到">
          <el-input-number v-model="form.receivedQuantity" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="优先级">
          <el-select v-model="form.isRecommend">
            <el-option label="普通" :value="0" />
            <el-option label="紧急" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="进行中" value="active" />
            <el-option label="已完成" value="completed" />
          </el-select>
        </el-form-item>
        <el-form-item label="需求描述">
          <el-input v-model="form.description" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDonateNeedList, getDonateNeedById, createDonateNeed, updateDonateNeed, deleteDonateNeed } from '@/api/index'

const tableData = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('发布需求')
const areaArray = ref([])

const areaProps = {
  expandTrigger: 'hover',
  label: 'label',
  value: 'value',
  children: 'children'
}

// 全国省市区数据
const areaOptions = [
  {
    value: '北京市',
    label: '北京市',
    children: [
      {
        value: '北京市',
        label: '北京市',
        children: [
          { value: '东城区', label: '东城区' },
          { value: '西城区', label: '西城区' },
          { value: '朝阳区', label: '朝阳区' },
          { value: '海淀区', label: '海淀区' },
          { value: '丰台区', label: '丰台区' },
          { value: '石景山区', label: '石景山区' },
          { value: '通州区', label: '通州区' },
          { value: '顺义区', label: '顺义区' },
          { value: '房山区', label: '房山区' },
          { value: '大兴区', label: '大兴区' }
        ]
      }
    ]
  },
  {
    value: '上海市',
    label: '上海市',
    children: [
      {
        value: '上海市',
        label: '上海市',
        children: [
          { value: '黄浦区', label: '黄浦区' },
          { value: '徐汇区', label: '徐汇区' },
          { value: '长宁区', label: '长宁区' },
          { value: '静安区', label: '静安区' },
          { value: '普陀区', label: '普陀区' },
          { value: '虹口区', label: '虹口区' },
          { value: '杨浦区', label: '杨浦区' },
          { value: '浦东新区', label: '浦东新区' },
          { value: '闵行区', label: '闵行区' },
          { value: '宝山区', label: '宝山区' }
        ]
      }
    ]
  },
  {
    value: '广东省',
    label: '广东省',
    children: [
      {
        value: '广州市',
        label: '广州市',
        children: [
          { value: '天河区', label: '天河区' },
          { value: '越秀区', label: '越秀区' },
          { value: '荔湾区', label: '荔湾区' },
          { value: '海珠区', label: '海珠区' },
          { value: '白云区', label: '白云区' },
          { value: '番禺区', label: '番禺区' },
          { value: '花都区', label: '花都区' }
        ]
      },
      {
        value: '深圳市',
        label: '深圳市',
        children: [
          { value: '福田区', label: '福田区' },
          { value: '罗湖区', label: '罗湖区' },
          { value: '南山区', label: '南山区' },
          { value: '宝安区', label: '宝安区' },
          { value: '龙岗区', label: '龙岗区' },
          { value: '龙华区', label: '龙华区' },
          { value: '坪山区', label: '坪山区' }
        ]
      },
      {
        value: '珠海市',
        label: '珠海市',
        children: [
          { value: '香洲区', label: '香洲区' },
          { value: '斗门区', label: '斗门区' },
          { value: '金湾区', label: '金湾区' }
        ]
      },
      {
        value: '佛山市',
        label: '佛山市',
        children: [
          { value: '禅城区', label: '禅城区' },
          { value: '南海区', label: '南海区' },
          { value: '顺德区', label: '顺德区' },
          { value: '三水区', label: '三水区' }
        ]
      }
    ]
  },
  {
    value: '浙江省',
    label: '浙江省',
    children: [
      {
        value: '杭州市',
        label: '杭州市',
        children: [
          { value: '上城区', label: '上城区' },
          { value: '下城区', label: '下城区' },
          { value: '江干区', label: '江干区' },
          { value: '拱墅区', label: '拱墅区' },
          { value: '西湖区', label: '西湖区' },
          { value: '滨江区', label: '滨江区' },
          { value: '余杭区', label: '余杭区' }
        ]
      },
      {
        value: '宁波市',
        label: '宁波市',
        children: [
          { value: '海曙区', label: '海曙区' },
          { value: '江北区', label: '江北区' },
          { value: '北仑区', label: '北仑区' },
          { value: '镇海区', label: '镇海区' },
          { value: '鄞州区', label: '鄞州区' }
        ]
      }
    ]
  },
  {
    value: '江苏省',
    label: '江苏省',
    children: [
      {
        value: '南京市',
        label: '南京市',
        children: [
          { value: '玄武区', label: '玄武区' },
          { value: '秦淮区', label: '秦淮区' },
          { value: '鼓楼区', label: '鼓楼区' },
          { value: '建邺区', label: '建邺区' },
          { value: '栖霞区', label: '栖霞区' },
          { value: '雨花台区', label: '雨花台区' }
        ]
      },
      {
        value: '苏州市',
        label: '苏州市',
        children: [
          { value: '姑苏区', label: '姑苏区' },
          { value: '相城区', label: '相城区' },
          { value: '吴中区', label: '吴中区' },
          { value: '虎丘区', label: '虎丘区' },
          { value: '吴江区', label: '吴江区' }
        ]
      }
    ]
  },
  {
    value: '山东省',
    label: '山东省',
    children: [
      {
        value: '济南市',
        label: '济南市',
        children: [
          { value: '历下区', label: '历下区' },
          { value: '市中区', label: '市中区' },
          { value: '槐荫区', label: '槐荫区' },
          { value: '天桥区', label: '天桥区' },
          { value: '历城区', label: '历城区' }
        ]
      },
      {
        value: '青岛市',
        label: '青岛市',
        children: [
          { value: '市南区', label: '市南区' },
          { value: '市北区', label: '市北区' },
          { value: '黄岛区', label: '黄岛区' },
          { value: '崂山区', label: '崂山区' },
          { value: '李沧区', label: '李沧区' }
        ]
      }
    ]
  },
  {
    value: '四川省',
    label: '四川省',
    children: [
      {
        value: '成都市',
        label: '成都市',
        children: [
          { value: '锦江区', label: '锦江区' },
          { value: '青羊区', label: '青羊区' },
          { value: '金牛区', label: '金牛区' },
          { value: '武侯区', label: '武侯区' },
          { value: '成华区', label: '成华区' },
          { value: '龙泉驿区', label: '龙泉驿区' }
        ]
      }
    ]
  },
  {
    value: '湖北省',
    label: '湖北省',
    children: [
      {
        value: '武汉市',
        label: '武汉市',
        children: [
          { value: '江岸区', label: '江岸区' },
          { value: '江汉区', label: '江汉区' },
          { value: '硚口区', label: '硚口区' },
          { value: '汉阳区', label: '汉阳区' },
          { value: '武昌区', label: '武昌区' },
          { value: '青山区', label: '青山区' }
        ]
      }
    ]
  },
  {
    value: '湖南省',
    label: '湖南省',
    children: [
      {
        value: '长沙市',
        label: '长沙市',
        children: [
          { value: '芙蓉区', label: '芙蓉区' },
          { value: '天心区', label: '天心区' },
          { value: '岳麓区', label: '岳麓区' },
          { value: '开福区', label: '开福区' },
          { value: '雨花区', label: '雨花区' },
          { value: '望城区', label: '望城区' }
        ]
      }
    ]
  },
  {
    value: '河南省',
    label: '河南省',
    children: [
      {
        value: '郑州市',
        label: '郑州市',
        children: [
          { value: '中原区', label: '中原区' },
          { value: '二七区', label: '二七区' },
          { value: '管城回族区', label: '管城回族区' },
          { value: '金水区', label: '金水区' },
          { value: '惠济区', label: '惠济区' }
        ]
      }
    ]
  },
  {
    value: '河北省',
    label: '河北省',
    children: [
      {
        value: '石家庄市',
        label: '石家庄市',
        children: [
          { value: '长安区', label: '长安区' },
          { value: '桥西区', label: '桥西区' },
          { value: '新华区', label: '新华区' },
          { value: '井陉矿区', label: '井陉矿区' },
          { value: '裕华区', label: '裕华区' }
        ]
      }
    ]
  },
  {
    value: '福建省',
    label: '福建省',
    children: [
      {
        value: '福州市',
        label: '福州市',
        children: [
          { value: '鼓楼区', label: '鼓楼区' },
          { value: '台江区', label: '台江区' },
          { value: '仓山区', label: '仓山区' },
          { value: '马尾区', label: '马尾区' },
          { value: '晋安区', label: '晋安区' }
        ]
      },
      {
        value: '厦门市',
        label: '厦门市',
        children: [
          { value: '思明区', label: '思明区' },
          { value: '海沧区', label: '海沧区' },
          { value: '湖里区', label: '湖里区' },
          { value: '集美区', label: '集美区' },
          { value: '同安区', label: '同安区' },
          { value: '翔安区', label: '翔安区' }
        ]
      }
    ]
  },
  {
    value: '安徽省',
    label: '安徽省',
    children: [
      {
        value: '合肥市',
        label: '合肥市',
        children: [
          { value: '瑶海区', label: '瑶海区' },
          { value: '庐阳区', label: '庐阳区' },
          { value: '蜀山区', label: '蜀山区' },
          { value: '包河区', label: '包河区' },
          { value: '长丰县', label: '长丰县' }
        ]
      }
    ]
  },
  {
    value: '江西省',
    label: '江西省',
    children: [
      {
        value: '南昌市',
        label: '南昌市',
        children: [
          { value: '东湖区', label: '东湖区' },
          { value: '西湖区', label: '西湖区' },
          { value: '青云谱区', label: '青云谱区' },
          { value: '青山湖区', label: '青山湖区' },
          { value: '新建区', label: '新建区' }
        ]
      }
    ]
  },
  {
    value: '山西省',
    label: '山西省',
    children: [
      {
        value: '太原市',
        label: '太原市',
        children: [
          { value: '小店区', label: '小店区' },
          { value: '迎泽区', label: '迎泽区' },
          { value: '杏花岭区', label: '杏花岭区' },
          { value: '尖草坪区', label: '尖草坪区' },
          { value: '万柏林区', label: '万柏林区' },
          { value: '晋源区', label: '晋源区' }
        ]
      }
    ]
  },
  {
    value: '陕西省',
    label: '陕西省',
    children: [
      {
        value: '西安市',
        label: '西安市',
        children: [
          { value: '新城区', label: '新城区' },
          { value: '碑林区', label: '碑林区' },
          { value: '莲湖区', label: '莲湖区' },
          { value: '灞桥区', label: '灞桥区' },
          { value: '未央区', label: '未央区' },
          { value: '雁塔区', label: '雁塔区' },
          { value: '长安区', label: '长安区' }
        ]
      }
    ]
  },
  {
    value: '广西壮族自治区',
    label: '广西壮族自治区',
    children: [
      {
        value: '南宁市',
        label: '南宁市',
        children: [
          { value: '兴宁区', label: '兴宁区' },
          { value: '青秀区', label: '青秀区' },
          { value: '江南区', label: '江南区' },
          { value: '西乡塘区', label: '西乡塘区' },
          { value: '良庆区', label: '良庆区' }
        ]
      }
    ]
  },
  {
    value: '云南省',
    label: '云南省',
    children: [
      {
        value: '昆明市',
        label: '昆明市',
        children: [
          { value: '五华区', label: '五华区' },
          { value: '盘龙区', label: '盘龙区' },
          { value: '官渡区', label: '官渡区' },
          { value: '西山区', label: '西山区' },
          { value: '东川区', label: '东川区' },
          { value: '呈贡区', label: '呈贡区' }
        ]
      }
    ]
  },
  {
    value: '贵州省',
    label: '贵州省',
    children: [
      {
        value: '贵阳市',
        label: '贵阳市',
        children: [
          { value: '南明区', label: '南明区' },
          { value: '云岩区', label: '云岩区' },
          { value: '花溪区', label: '花溪区' },
          { value: '乌当区', label: '乌当区' },
          { value: '白云区', label: '白云区' },
          { value: '观山湖区', label: '观山湖区' }
        ]
      }
    ]
  },
  {
    value: '重庆市',
    label: '重庆市',
    children: [
      {
        value: '重庆市',
        label: '重庆市',
        children: [
          { value: '万州区', label: '万州区' },
          { value: '涪陵区', label: '涪陵区' },
          { value: '渝中区', label: '渝中区' },
          { value: '大渡口区', label: '大渡口区' },
          { value: '江北区', label: '江北区' },
          { value: '沙坪坝区', label: '沙坪坝区' },
          { value: '九龙坡区', label: '九龙坡区' },
          { value: '南岸区', label: '南岸区' },
          { value: '渝北区', label: '渝北区' },
          { value: '巴南区', label: '巴南区' }
        ]
      }
    ]
  },
  {
    value: '天津市',
    label: '天津市',
    children: [
      {
        value: '天津市',
        label: '天津市',
        children: [
          { value: '和平区', label: '和平区' },
          { value: '河东区', label: '河东区' },
          { value: '河西区', label: '河西区' },
          { value: '南开区', label: '南开区' },
          { value: '河北区', label: '河北区' },
          { value: '红桥区', label: '红桥区' },
          { value: '东丽区', label: '东丽区' },
          { value: '西青区', label: '西青区' }
        ]
      }
    ]
  },
  {
    value: '海南省',
    label: '海南省',
    children: [
      {
        value: '海口市',
        label: '海口市',
        children: [
          { value: '秀英区', label: '秀英区' },
          { value: '龙华区', label: '龙华区' },
          { value: '琼山区', label: '琼山区' },
          { value: '美兰区', label: '美兰区' }
        ]
      },
      {
        value: '三亚市',
        label: '三亚市',
        children: [
          { value: '海棠区', label: '海棠区' },
          { value: '吉阳区', label: '吉阳区' },
          { value: '天涯区', label: '天涯区' },
          { value: '崖州区', label: '崖州区' }
        ]
      }
    ]
  }
]

const form = ref({
  id: null,
  title: '',
  province: '',
  city: '',
  district: '',
  address: '',
  category: '',
  totalQuantity: 1,
  receivedQuantity: 0,
  isRecommend: 0,
  status: 'active',
  description: ''
})

const loadData = async () => {
  try {
    const res = await getDonateNeedList({ page: page.value, pageSize: pageSize.value })
    if (res.data) {
      tableData.value = (res.data.records || []).map(item => ({
        ...item,
        area: `${item.province || ''}${item.city || ''}${item.district || ''}`,
        quantity: item.totalQuantity,
        received: item.receivedQuantity,
        priority: item.isRecommend ? '紧急' : '普通'
      }))
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载需求数据失败:', error)
    ElMessage.error('加载数据失败')
  }
}

const handleAreaChange = (value) => {
  if (value && value.length === 3) {
    form.value.province = value[0]
    form.value.city = value[1]
    form.value.district = value[2]
  } else if (value && value.length === 2) {
    form.value.province = value[0]
    form.value.city = value[1]
    form.value.district = ''
  } else if (value && value.length === 1) {
    form.value.province = value[0]
    form.value.city = ''
    form.value.district = ''
  } else {
    form.value.province = ''
    form.value.city = ''
    form.value.district = ''
  }
}

const handleAdd = () => {
  dialogTitle.value = '发布需求'
  form.value = {
    id: null,
    title: '',
    province: '',
    city: '',
    district: '',
    address: '',
    category: '',
    totalQuantity: 1,
    receivedQuantity: 0,
    isRecommend: 0,
    status: 'active',
    description: ''
  }
  areaArray.value = []
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  dialogTitle.value = '编辑需求'
  try {
    const res = await getDonateNeedById(row.id)
    if (res.data) {
      form.value = { ...res.data }
      // 回显地区选择
      if (res.data.province && res.data.city && res.data.district) {
        areaArray.value = [res.data.province, res.data.city, res.data.district]
      } else if (res.data.province && res.data.city) {
        areaArray.value = [res.data.province, res.data.city]
      } else if (res.data.province) {
        areaArray.value = [res.data.province]
      } else {
        areaArray.value = []
      }
      dialogVisible.value = true
    }
  } catch (error) {
    console.error('获取需求详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

const handleSubmit = async () => {
  try {
    if (!form.value.title || !form.value.category) {
      ElMessage.warning('请填写完整信息')
      return
    }
    if (!form.value.province || !form.value.city) {
      ElMessage.warning('请选择地区')
      return
    }
    
    if (form.value.id) {
      await updateDonateNeed(form.value)
      ElMessage.success('更新成功')
    } else {
      await createDonateNeed(form.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error('操作失败')
  }
}

const handleComplete = (row) => {
  ElMessageBox.confirm('确定要标记该需求为完成吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      await updateDonateNeed({ ...row, status: 'completed' })
      ElMessage.success('已标记为完成')
      loadData()
    } catch (error) {
      console.error('操作失败:', error)
      ElMessage.error('操作失败')
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该需求吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteDonateNeed(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  })
}

const getCategoryLabel = (category) => {
  const map = {
    'clothes': '衣物',
    'books': '书籍',
    'stationery': '文具',
    'daily': '生活用品',
    'other': '其他'
  }
  return map[category] || category
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
