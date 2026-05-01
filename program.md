# autoresearch for VRP Optimization

这是一项让智能体自主进行VRP（车辆路径规划）优化算法研究的实验。

## 设置

进行新实验时，与用户协作完成以下步骤：

1. **确定运行标签（run tag）**：根据今天的日期提出一个标签（例如 `apr14`）。分支 `autoresearch/<tag>` 必须尚不存在——这是一次全新的运行。
2. **创建分支**：从当前 master 执行 `git checkout -b autoresearch/<tag>`。
3. **阅读作用范围内的文件**：完整阅读以下文件以获取上下文：
   - `README.md` —— 仓库背景说明。
   - `model/src/main/java/com/sf/app/App.java` —— 主入口文件。
   - `model/src/main/java/com/sf/app/InitSolution.java` —— 初始解生成。
   - `model/src/main/java/com/sf/app/OutputSolution.java` —— 结果输出。
   - `model/src/main/resources/config.xml` —— 优化器配置文件（可修改）。
   - `model/src/main/java/com/sf/domain/` —— 领域模型（谨慎修改）。
   - `model/src/main/java/com/sf/score/` —— 评分计算（谨慎修改）。
4. **验证数据是否存在**：检查 `model/src/main/resources/input/` 中是否包含输入数据文件（如 `C1_2_1.TXT`）。
5. **初始化 results.tsv**：创建 `results.tsv`，仅包含表头行。基线数据将在第一次运行后记录。
6. **确认并继续**：确认设置无误。

一旦获得确认，就开始实验。

## 实验

每次实验在本地环境上运行。训练脚本以 **固定 10 分钟的时间预算** 运行（wall clock 运行时间，不包括启动/编译）。

**你能做的事：**
- 修改 `model/src/main/resources/config.xml` —— 可以调整局部搜索和构造启发式算法的配置。
- 修改 `model/src/main/java/com/sf/app/` 下的文件 —— 可以调整初始解生成和结果输出逻辑。
- 调整领域模型和评分计算 —— 谨慎修改，确保不破坏现有功能。

**你不能做的事：**
- 修改 `scoreDirectorFactory`、`solutionClass`、`entityClass`、`termination` 等核心配置。
- 安装新依赖或修改项目结构。
- 改变问题的基本定义（如客户、车辆、仓库的基本属性）。

**目标很简单：得到最低的总距离（total distance）。** 因为时间预算是固定的，你不需要担心运行时长——它永远是 10 分钟。

**显存（RAM）** 是软约束。为获得显著的总距离提升可以适当增加，但不应大幅膨胀。

**简洁性准则**：在效果相当的情况下，越简单越好。一个带来微小改进但增加了丑陋复杂性的改动不值得保留。反过来，删除代码还能达到同等或更好的效果——那是巨大的胜利。

**第一次运行**：你的首次运行应该永远用于建立基线，所以应该原样运行训练脚本，不做任何修改。

## 输出格式

脚本运行完毕后会在 `results/` 目录生成类似如下的结果文件：

```
vrp_demo_20260414_143150.sol
```

结果文件中包含：
- 实例名称
- 总成本（总距离）
- 车辆数量
- 详细的路线信息

你可以从结果文件中提取关键指标：

```bash
grep "Cost:" results/vrp_demo_*.sol | tail -n 1
```

## 记录结果

实验完成后，将结果记录到 `results.tsv`（制表符分隔）。

TSV 有一行表头和 5 列：

```
commit	val_distance	memory_gb	status	description
```

1. git 提交哈希（短格式，7 位字符）
2. 达成的总距离（例如 1234.56）——崩溃时填写 0.00
3. 峰值内存 GB，保留一位小数（例如 1.2）——崩溃时填写 0.0
4. 状态：`keep`（保留）、`discard`（丢弃）或 `crash`（崩溃）
5. 简要描述本次实验尝试了什么

示例：

```
commit	val_distance	memory_gb	status	description
a1b2c3d	1234.56	1.2	keep	baseline（基线）
b2c3d4e	1200.45	1.3	keep	调整局部搜索权重
c3d4e5f	1250.78	1.2	discard	修改接受策略
d4e5f6g	0.00	0.0	crash	配置文件错误
```

## 实验循环

实验在专用分支上运行（例如 `autoresearch/apr14`）。

**无限循环（LOOP FOREVER）**：

1. 查看 git 状态：当前分支/提交
2. 通过直接修改代码，将实验想法写入 `config.xml` 或相关 Java 文件
3. git commit
4. 运行实验：`java -cp "model/target/classes;model/lib/*" com.sf.app.App`
5. 读取结果：`grep "Cost:" results/vrp_demo_*.sol | tail -n 1`
6. 如果运行失败，查看日志并尝试修复。如果多次尝试仍无法解决，就放弃。
7. 将结果记录到 tsv 中（注意：**不要提交 results.tsv**，让它保持未跟踪状态）
8. 如果总距离降低了（更好），则"推进"分支，保留该 git 提交
9. 如果总距离持平或更差，则 git reset 回退到起始位置

核心思路是：你是一个完全自主的研究员，在尝试各种VRP优化方案。成功了就保留，失败了就丢弃。你在不断"推进"分支以便持续迭代。

**超时**：每次实验大约需要 10 分钟（加上几秒启动和评估开销）。如果运行超过 20 分钟，杀掉它并视为失败（丢弃并回退）。

**崩溃处理**：如果运行崩溃（错误、bug 等），自行判断：如果是简单问题（如配置错误、路径问题），修复并重新运行。如果方案本身根本上就有问题，直接跳过，在 tsv 中记录 "crash" 状态，然后继续。

**永远不要停止**：一旦实验循环开始（初始设置完成后），**不要** 暂停来问人类是否应该继续。人类可能正在睡觉，或已离开电脑，期望你 **无限期地持续工作**，直到被手动停止。你是自主的。如果灵感枯竭，就再想想——尝试不同的局部搜索策略、调整构造启发式算法、优化评分计算等。循环会一直运行，直到人类打断你，没有例外。
