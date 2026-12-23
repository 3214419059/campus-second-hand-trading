// 校内自提点与宿舍楼栋三级联动数据
const dormFloors = [
  { value: '一楼大厅', label: '一楼大厅' },
  { value: '一层', label: '一层' },
  { value: '二层', label: '二层' },
  { value: '三层', label: '三层' },
  { value: '四层', label: '四层' },
  { value: '五层', label: '五层' },
  { value: '六层', label: '六层' }
];

const publicSpots = [
  { value: '主入口', label: '主入口' },
  { value: '一楼大厅', label: '一楼大厅' },
  { value: '东侧空地', label: '东侧空地' },
  { value: '西侧空地', label: '西侧空地' }
];

const buildDormChildren = (start, end) => {
  const list = [];
  for (let i = start; i <= end; i++) {
    list.push({
      value: `${i}号楼`,
      label: `${i}号楼`,
      children: dormFloors
    });
  }
  return list;
};

const options = [
  {
    value: '男生宿舍',
    label: '男生宿舍',
    children: buildDormChildren(10, 16)
  },
  {
    value: '女生宿舍',
    label: '女生宿舍',
    children: buildDormChildren(1, 9)
  },
  {
    value: '校内公共自提点',
    label: '校内公共自提点',
    children: [
      { value: '图书馆', label: '图书馆', children: publicSpots },
      { value: '第一教学楼', label: '第一教学楼', children: publicSpots },
      { value: '第二教学楼', label: '第二教学楼', children: publicSpots },
      { value: '一食堂广场', label: '一食堂广场', children: publicSpots },
      { value: '二食堂门口', label: '二食堂门口', children: publicSpots },
      { value: '南门菜鸟驿站', label: '南门菜鸟驿站', children: publicSpots },
      { value: '大学生活动中心', label: '大学生活动中心', children: publicSpots },
      { value: '操场北侧看台', label: '操场北侧看台', children: publicSpots }
    ]
  }
];

export default options;
